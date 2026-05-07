package com.identityengine.engine.dtos.smsoffering;

import com.identityengine.engine.data.enums.SmsAuthScheme;
import com.identityengine.engine.data.enums.SmsProvider;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AdminSmsProviderOfferingResponseDto {

    private UUID id;
    private String displayName;
    private SmsProvider provider;
    private SmsAuthScheme authScheme;
    private String apiKey;
    private boolean enabled;
    private BigDecimal pricePerSms;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
