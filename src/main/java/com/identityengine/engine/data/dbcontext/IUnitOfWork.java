package com.identityengine.engine.data.dbcontext;

import com.identityengine.engine.data.repositories.*;

public interface IUnitOfWork {

    ClientRepository getClientRepository();

    ApiKeyRepository getApiKeyRepository();

    UserRepository getUserRepository();

    AuthSessionRepository getAuthSessionRepository();

    AuthChallengeRepository getAuthChallengeRepository();

    SmsProviderOfferingRepository getSmsProviderOfferingRepository();

    DepositRepository getDepositRepository();

    PortalUserRepository getPortalUserRepository();

    SmsLogRepository getSmsLogRepository();

    ActivityLogRepository getActivityLogRepository();

    void complete();
}
