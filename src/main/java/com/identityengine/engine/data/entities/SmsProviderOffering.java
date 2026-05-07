package com.identityengine.engine.data.entities;

import com.identityengine.engine.data.enums.SmsAuthScheme;
import com.identityengine.engine.data.enums.SmsProvider;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "sms_provider_offerings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SmsProviderOffering extends BaseEntity {

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SmsProvider provider;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_scheme", nullable = false, length = 32)
    private SmsAuthScheme authScheme;

    @Column(name = "api_key", nullable = false)
    private String apiKey;

    @Column(nullable = false)
    private boolean enabled = true;

    /** GHS charged per successful SMS when this offering is used. */
    @Column(name = "price_per_sms", nullable = false, precision = 14, scale = 4)
    private BigDecimal pricePerSms = BigDecimal.ZERO;
}
