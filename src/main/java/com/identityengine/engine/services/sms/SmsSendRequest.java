package com.identityengine.engine.services.sms;

import com.identityengine.engine.data.enums.SmsAuthScheme;

public record SmsSendRequest(
        String phone,
        String otp,
        SmsAuthScheme authScheme,
        String apiKey,
        String senderId) {}
