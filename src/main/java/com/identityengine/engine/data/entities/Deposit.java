package com.identityengine.engine.data.entities;

import com.identityengine.engine.data.enums.DepositStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "deposits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Deposit extends BaseEntity {

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String currency = "GHS";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DepositStatus status = DepositStatus.PENDING;

    @Column(nullable = false, unique = true)
    private String reference;

    private LocalDateTime paidAt;

    /**
     * Wallet balance after this completed deposit is applied (deposits to date minus SMS spend to date).
     */
    @Column(name = "current_balance", precision = 14, scale = 4)
    private BigDecimal currentBalance;

    /**
     * Spendable balance after this deposit; same as {@link #currentBalance} when no holds apply.
     */
    @Column(name = "available_balance", precision = 14, scale = 4)
    private BigDecimal availableBalance;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "portal_user_id", nullable = false)
    private PortalUser portalUser;
}
