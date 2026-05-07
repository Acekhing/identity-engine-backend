package com.identityengine.engine.dtos.billing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortalBillingSummaryDto {

    private BigDecimal totalDepositsGhs;
    private BigDecimal totalSmsSpendGhs;
    private BigDecimal balanceGhs;
    /** Ledger balance (deposits minus SMS spend); matches {@link #balanceGhs}. */
    private BigDecimal currentBalanceGhs;
    /** Funds available for SMS and charges; matches {@link #balanceGhs} until pending holds exist. */
    private BigDecimal availableBalanceGhs;
}
