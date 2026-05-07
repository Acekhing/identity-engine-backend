package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.*;
import com.identityengine.engine.data.enums.ClientStatus;
import com.identityengine.engine.dtos.authflow.*;
import com.identityengine.engine.dtos.sms.SmsEvent;
import com.identityengine.engine.exceptions.InsufficientSmsBalanceException;
import com.identityengine.engine.exceptions.InvalidApiKeyException;
import com.identityengine.engine.services.implementations.sms.SmsEventProducer;
import com.identityengine.engine.services.interfaces.IPortalBillingService;
import com.identityengine.engine.services.sms.EffectiveSmsDispatch;
import com.identityengine.engine.services.sms.SmsOfferingResolver;
import com.identityengine.engine.services.interfaces.IAuthFlowService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthFlowServiceImpl implements IAuthFlowService {

    private final IUnitOfWork unitOfWork;
    private final SmsEventProducer smsEventProducer;
    private final SmsOfferingResolver smsOfferingResolver;
    private final IPortalBillingService portalBillingService;

    private static final BCryptPasswordEncoder OTP_ENCODER = new BCryptPasswordEncoder();
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int OTP_LENGTH = 6;
    private static final int SESSION_TTL_MINUTES = 10;
    private static final int OTP_TTL_MINUTES = 5;
    private static final int MAX_OTP_ATTEMPTS = 3;

    /**
     * Reuses an in-flight pending placeholder session for this client when one exists (not expired,
     * OTP not yet verified). Concurrent initiate calls may share that session; use explicit session
     * IDs if you need strict per-device isolation.
     */
    @Override
    public InitiateAuthResponseDto initiateAuth(InitiateAuthDto dto) {
        Client client = unitOfWork.getClientRepository().findByApiKey_KeyValueWithPortalSmsPreference(dto.getApiKey())
                .orElseThrow(InvalidApiKeyException::new);

        if (client.getStatus() != ClientStatus.Active) {
            throw new IllegalStateException("Client is not active");
        }

        ensureDeveloperCanAffordOneOtpSms(client);

        String state = UUID.randomUUID().toString();
        String pkceChallenge = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        List<AuthSession> reuseCandidates = unitOfWork.getAuthSessionRepository()
                .findReusablePendingSessions(client.getId(), now, PageRequest.of(0, 1));

        AuthSession saved;
        if (!reuseCandidates.isEmpty()) {
            AuthSession session = reuseCandidates.getFirst();
            session.setRedirectUri(dto.getRedirectUri());
            session.setState(state);
            session.setPkceChallenge(pkceChallenge);
            session.setExpiresAt(now.plusMinutes(SESSION_TTL_MINUTES));
            session.setAuthChallenge(null);
            saved = unitOfWork.getAuthSessionRepository().save(session);
        } else {
            AuthSession session = new AuthSession();
            session.setRedirectUri(dto.getRedirectUri());
            session.setState(state);
            session.setPkceChallenge(pkceChallenge);
            session.setExpiresAt(now.plusMinutes(SESSION_TTL_MINUTES));

            User tempUser = new User();
            tempUser.setPhone("pending");
            tempUser.setCountry("pending");
            tempUser.setCountryCode("pending");
            tempUser.setClient(client);
            tempUser = unitOfWork.getUserRepository().save(tempUser);

            session.setUser(tempUser);
            saved = unitOfWork.getAuthSessionRepository().save(session);
        }
        unitOfWork.complete();

        String authUrl = "/auth/verify?session=" + saved.getId();

        return new InitiateAuthResponseDto(saved.getId(), authUrl);
    }

    @Override
    public OtpDispatchResponseDto submitPhone(SubmitPhoneDto dto) {
        AuthSession session = findActiveSession(dto.getSessionId());
        User user = session.getUser();

        User existingUser = unitOfWork.getUserRepository()
                .findByPhoneAndClientId(dto.getPhone(), user.getClient().getId())
                .orElse(null);

        if (existingUser != null && !existingUser.getId().equals(user.getId())) {
            // Reassign session before deleting the placeholder user so the session row is not
            // removed by ON DELETE CASCADE when the placeholder user is deleted.
            User previousUser = user;
            session.setUser(existingUser);
            unitOfWork.getAuthSessionRepository().save(session);
            unitOfWork.complete();
            if ("pending".equals(previousUser.getPhone())) {
                unitOfWork.getUserRepository().delete(previousUser);
            }
        } else {
            user.setPhone(dto.getPhone());
            user.setCountry(dto.getCountry());
            user.setCountryCode(dto.getCountryCode());
            unitOfWork.getUserRepository().save(user);
        }

        Client client = refreshClientForSmsBalance(session.getUser().getClient().getId());
        ensureDeveloperCanAffordOneOtpSms(client);

        String otp = generateOtp();
        String otpHash = OTP_ENCODER.encode(otp);

        AuthChallenge challenge = session.getAuthChallenge();
        if (challenge != null) {
            challenge.setPhone(dto.getPhone());
            challenge.setOtpHash(otpHash);
            challenge.setStatus("PENDING");
            challenge.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_TTL_MINUTES));
            challenge.setAttempts(0);
        } else {
            challenge = new AuthChallenge();
            challenge.setPhone(dto.getPhone());
            challenge.setChannel("SMS");
            challenge.setOtpHash(otpHash);
            challenge.setStatus("PENDING");
            challenge.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_TTL_MINUTES));
            challenge.setAttempts(0);
            challenge.setAuthSession(session);
        }

        unitOfWork.getAuthChallengeRepository().save(challenge);
        unitOfWork.complete();

        EffectiveSmsDispatch sms = smsOfferingResolver
                .resolveForClient(client)
                .orElseThrow(() -> new IllegalStateException(
                        "SMS is not configured. An administrator must add an enabled Hubtel SMS offering."));

        smsEventProducer.sendOtpEvent(new SmsEvent(
                client.getId(),
                dto.getPhone(),
                otp,
                sms.provider().name(),
                sms.offeringId()));

        return new OtpDispatchResponseDto(null);
    }

    @Override
    public VerifyOtpResponseDto verifyOtp(VerifyOtpDto dto) {
        AuthSession session = findActiveSession(dto.getSessionId());
        AuthChallenge challenge = session.getAuthChallenge();

        if (challenge == null) {
            throw new IllegalStateException("No OTP challenge found for this session");
        }

        if (!"PENDING".equals(challenge.getStatus())) {
            throw new IllegalStateException("OTP challenge is no longer pending");
        }

        if (challenge.getExpiresAt().isBefore(LocalDateTime.now())) {
            challenge.setStatus("EXPIRED");
            unitOfWork.getAuthChallengeRepository().save(challenge);
            unitOfWork.complete();
            throw new IllegalStateException("OTP has expired");
        }

        if (challenge.getAttempts() >= MAX_OTP_ATTEMPTS) {
            challenge.setStatus("BLOCKED");
            unitOfWork.getAuthChallengeRepository().save(challenge);
            unitOfWork.complete();
            throw new IllegalStateException("Maximum OTP attempts exceeded");
        }

        challenge.setAttempts(challenge.getAttempts() + 1);

        if (!OTP_ENCODER.matches(dto.getOtp(), challenge.getOtpHash())) {
            unitOfWork.getAuthChallengeRepository().save(challenge);
            unitOfWork.complete();
            throw new IllegalArgumentException("Invalid OTP");
        }

        challenge.setStatus("VERIFIED");
        unitOfWork.getAuthChallengeRepository().save(challenge);

        User user = session.getUser();
        user.setVerifiedAt(LocalDateTime.now());
        user.setLastLogin(LocalDateTime.now());
        unitOfWork.getUserRepository().save(user);

        ActivityLog activityLog = new ActivityLog();
        activityLog.setAction("OTP Verified");
        activityLog.setDetail("Phone " + challenge.getPhone() + " verified for client " + user.getClient().getName());
        unitOfWork.getActivityLogRepository().save(activityLog);

        unitOfWork.complete();

        String authCode = UUID.randomUUID().toString();

        return new VerifyOtpResponseDto(
                session.getRedirectUri(),
                authCode,
                session.getState()
        );
    }

    @Override
    public OtpDispatchResponseDto resendOtp(ResendOtpDto dto) {
        AuthSession session = findActiveSession(dto.getSessionId());
        AuthChallenge challenge = session.getAuthChallenge();

        if (challenge == null) {
            throw new IllegalStateException("No OTP challenge found — submit phone first");
        }

        Client client = refreshClientForSmsBalance(session.getUser().getClient().getId());
        ensureDeveloperCanAffordOneOtpSms(client);

        String otp = generateOtp();
        String otpHash = OTP_ENCODER.encode(otp);

        challenge.setOtpHash(otpHash);
        challenge.setStatus("PENDING");
        challenge.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_TTL_MINUTES));
        challenge.setAttempts(0);
        unitOfWork.getAuthChallengeRepository().save(challenge);
        unitOfWork.complete();

        EffectiveSmsDispatch sms = smsOfferingResolver
                .resolveForClient(client)
                .orElseThrow(() -> new IllegalStateException(
                        "SMS is not configured. An administrator must add an enabled Hubtel SMS offering."));

        smsEventProducer.sendOtpEvent(new SmsEvent(
                client.getId(),
                challenge.getPhone(),
                otp,
                sms.provider().name(),
                sms.offeringId()));

        return new OtpDispatchResponseDto(null);
    }

    private Client refreshClientForSmsBalance(UUID clientId) {
        return unitOfWork.getClientRepository().findByIdWithPortalSmsPreference(clientId)
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));
    }

    private void ensureDeveloperCanAffordOneOtpSms(Client client) {
        UUID portalUserId = client.getPortalUser().getId();
        BigDecimal available = portalBillingService.getSummaryForPortalUser(portalUserId).getAvailableBalanceGhs();
        if (available == null) {
            available = BigDecimal.ZERO;
        }
        available = available.setScale(4, RoundingMode.HALF_UP);

        EffectiveSmsDispatch sms = smsOfferingResolver.resolveForClient(client)
                .orElseThrow(() -> new IllegalStateException(
                        "SMS is not configured. An administrator must add an enabled Hubtel SMS offering."));
        BigDecimal price = sms.pricePerSmsGhs();
        if (price == null) {
            price = BigDecimal.ZERO;
        }
        price = price.setScale(4, RoundingMode.HALF_UP);

        if (available.compareTo(price) < 0) {
            throw new InsufficientSmsBalanceException();
        }
    }

    private AuthSession findActiveSession(UUID sessionId) {
        AuthSession session = unitOfWork.getAuthSessionRepository().findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Auth session not found"));

        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Auth session has expired");
        }

        return session;
    }

    private String generateOtp() {
        int otp = SECURE_RANDOM.nextInt((int) Math.pow(10, OTP_LENGTH));
        return String.format("%0" + OTP_LENGTH + "d", otp);
    }
}
