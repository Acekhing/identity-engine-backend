package com.identityengine.engine.data.dbcontext;

import com.identityengine.engine.data.repositories.*;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UnitOfWork implements IUnitOfWork {

    private final ClientRepository clientRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final UserRepository userRepository;
    private final AuthSessionRepository authSessionRepository;
    private final AuthChallengeRepository authChallengeRepository;
    private final SmsProviderOfferingRepository smsProviderOfferingRepository;
    private final DepositRepository depositRepository;
    private final PortalUserRepository portalUserRepository;
    private final SmsLogRepository smsLogRepository;
    private final ActivityLogRepository activityLogRepository;
    private final EntityManager entityManager;

    @Override
    public ClientRepository getClientRepository() {
        return clientRepository;
    }

    @Override
    public ApiKeyRepository getApiKeyRepository() {
        return apiKeyRepository;
    }

    @Override
    public UserRepository getUserRepository() {
        return userRepository;
    }

    @Override
    public AuthSessionRepository getAuthSessionRepository() {
        return authSessionRepository;
    }

    @Override
    public AuthChallengeRepository getAuthChallengeRepository() {
        return authChallengeRepository;
    }

    @Override
    public SmsProviderOfferingRepository getSmsProviderOfferingRepository() {
        return smsProviderOfferingRepository;
    }

    @Override
    public DepositRepository getDepositRepository() {
        return depositRepository;
    }

    @Override
    public PortalUserRepository getPortalUserRepository() {
        return portalUserRepository;
    }

    @Override
    public SmsLogRepository getSmsLogRepository() {
        return smsLogRepository;
    }

    @Override
    public ActivityLogRepository getActivityLogRepository() {
        return activityLogRepository;
    }

    @Override
    public void complete() {
        entityManager.flush();
    }
}
