package com.identityengine.engine.dtos.deposit;

import com.identityengine.engine.data.enums.DepositStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class DepositResponseDto {

    private UUID id;
    private BigDecimal amount;
    private String currency;
    private DepositStatus status;
    private String reference;
    private LocalDateTime paidAt;
    private UUID portalUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    /** Snapshot after this deposit (null on legacy rows). */
    private BigDecimal currentBalance;
    private BigDecimal availableBalance;
}
