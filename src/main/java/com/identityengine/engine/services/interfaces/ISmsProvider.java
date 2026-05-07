package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.services.sms.SmsSendRequest;

public interface ISmsProvider {

    void sendOtp(SmsSendRequest request);

    String getProviderName();
}
