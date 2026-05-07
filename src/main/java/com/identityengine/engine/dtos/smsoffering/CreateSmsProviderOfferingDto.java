package com.identityengine.engine.dtos.smsoffering;

import com.identityengine.engine.data.enums.SmsAuthScheme;
import com.identityengine.engine.data.enums.SmsProvider;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateSmsProviderOfferingDto {

    @NotBlank
    private String displayName;

    @NotNull
    private SmsProvider provider;

    @NotNull
    private SmsAuthScheme authScheme;

    @NotBlank
    private String apiKey;

    private boolean enabled = true;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal pricePerSms;
}
