package com.identityengine.engine.data.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "sms_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SmsLog extends BaseEntity {

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "charge_amount_ghs", precision = 14, scale = 4)
    private BigDecimal chargeAmountGhs;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sms_provider_offering_id")
    private SmsProviderOffering smsProviderOffering;
}
