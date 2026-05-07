package com.identityengine.engine.services.implementations.sms;

import com.identityengine.engine.services.interfaces.ISmsProvider;
import com.identityengine.engine.services.sms.SmsAuthorizationHeaders;
import com.identityengine.engine.services.sms.SmsSendRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TwilioSmsProvider implements ISmsProvider {

    @Override
    public void sendOtp(SmsSendRequest request) {
        String authorization = SmsAuthorizationHeaders.authorizationHeaderValue(request);

        log.info(
                "Twilio SMS → To: {}, From: {}, scheme: {}",
                request.phone(),
                request.senderId(),
                request.authScheme());
        if (authorization != null) {
            log.debug("Twilio: use Authorization header (value not logged)");
        }
        log.debug("Twilio stub — OTP length: {}", request.otp() != null ? request.otp().length() : 0);
        log.warn("Twilio integration is a stub — implement with Twilio SDK for production");
    }

    @Override
    public String getProviderName() {
        return "TWILIO";
    }
}
