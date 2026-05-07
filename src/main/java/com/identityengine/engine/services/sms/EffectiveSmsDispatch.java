package com.identityengine.engine.services.sms;

import com.identityengine.engine.data.entities.SmsProviderOffering;
import com.identityengine.engine.data.enums.SmsProvider;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Resolved provider, unit price (GHS), and offering id for OTP dispatch (Kafka + logging).
 * Sender id comes from {@code app.sms.default-sender-id}, not the offering row.
 */
public record EffectiveSmsDispatch(SmsProvider provider, BigDecimal pricePerSmsGhs, UUID offeringId) {

    public static EffectiveSmsDispatch fromOffering(SmsProviderOffering offering) {
        return new EffectiveSmsDispatch(offering.getProvider(), offering.getPricePerSms(), offering.getId());
    }
}
