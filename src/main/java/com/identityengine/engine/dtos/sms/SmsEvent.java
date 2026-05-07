package com.identityengine.engine.dtos.sms;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsEvent {

    private UUID clientId;
    private String phone;
    private String otp;
    /** {@link com.identityengine.engine.data.enums.SmsProvider#name()} */
    private String provider;
    private UUID offeringId;
}
