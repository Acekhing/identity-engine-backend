package com.identityengine.engine.dtos.smsoffering;

import com.identityengine.engine.data.enums.SmsProvider;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicSmsProviderOfferingDto {

    private UUID id;
    private String displayName;
    private SmsProvider provider;
    private BigDecimal pricePerSms;
}
