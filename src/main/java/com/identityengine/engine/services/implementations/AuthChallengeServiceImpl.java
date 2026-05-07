package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.AuthChallenge;
import com.identityengine.engine.data.entities.AuthSession;
import com.identityengine.engine.dtos.authchallenge.AuthChallengeResponseDto;
import com.identityengine.engine.dtos.authchallenge.CreateAuthChallengeDto;
import com.identityengine.engine.dtos.authchallenge.UpdateAuthChallengeDto;
import com.identityengine.engine.services.interfaces.IAuthChallengeService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthChallengeServiceImpl implements IAuthChallengeService {

    private final IUnitOfWork unitOfWork;

    @Override
    @Transactional(readOnly = true)
    public List<AuthChallengeResponseDto> getAll() {
        return unitOfWork.getAuthChallengeRepository().findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthChallengeResponseDto getById(UUID id) {
        AuthChallenge challenge = unitOfWork.getAuthChallengeRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AuthChallenge not found with id: " + id));
        return toResponseDto(challenge);
    }

    @Override
    public AuthChallengeResponseDto create(CreateAuthChallengeDto dto) {
        AuthSession session = unitOfWork.getAuthSessionRepository().findById(dto.getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("AuthSession not found with id: " + dto.getSessionId()));

        AuthChallenge challenge = new AuthChallenge();
        challenge.setPhone(dto.getPhone());
        challenge.setChannel(dto.getChannel());
        challenge.setOtpHash(dto.getOtpHash());
        challenge.setStatus(dto.getStatus());
        challenge.setExpiresAt(dto.getExpiresAt());
        challenge.setAttempts(0);
        challenge.setAuthSession(session);

        AuthChallenge saved = unitOfWork.getAuthChallengeRepository().save(challenge);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public AuthChallengeResponseDto update(UUID id, UpdateAuthChallengeDto dto) {
        AuthChallenge challenge = unitOfWork.getAuthChallengeRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AuthChallenge not found with id: " + id));

        AuthSession session = unitOfWork.getAuthSessionRepository().findById(dto.getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("AuthSession not found with id: " + dto.getSessionId()));

        challenge.setPhone(dto.getPhone());
        challenge.setChannel(dto.getChannel());
        challenge.setOtpHash(dto.getOtpHash());
        challenge.setStatus(dto.getStatus());
        challenge.setExpiresAt(dto.getExpiresAt());
        challenge.setAttempts(dto.getAttempts());
        challenge.setAuthSession(session);

        AuthChallenge saved = unitOfWork.getAuthChallengeRepository().save(challenge);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public void delete(UUID id) {
        if (!unitOfWork.getAuthChallengeRepository().existsById(id)) {
            throw new EntityNotFoundException("AuthChallenge not found with id: " + id);
        }
        unitOfWork.getAuthChallengeRepository().deleteById(id);
        unitOfWork.complete();
    }

    private AuthChallengeResponseDto toResponseDto(AuthChallenge challenge) {
        AuthChallengeResponseDto dto = new AuthChallengeResponseDto();
        dto.setId(challenge.getId());
        dto.setPhone(challenge.getPhone());
        dto.setChannel(challenge.getChannel());
        dto.setOtpHash(challenge.getOtpHash());
        dto.setStatus(challenge.getStatus());
        dto.setExpiresAt(challenge.getExpiresAt());
        dto.setAttempts(challenge.getAttempts());
        dto.setSessionId(challenge.getAuthSession().getId());
        dto.setCreatedAt(challenge.getCreatedAt());
        dto.setUpdatedAt(challenge.getUpdatedAt());
        return dto;
    }
}
