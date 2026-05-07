package com.identityengine.engine.dtos.billing;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortalSmsLogItemDto {

    private UUID id;
    private LocalDateTime createdAt;
    private String phone;
    /** Raw provider code stored on the log (e.g. MOCK, TWILIO). */
    private String provider;
    /** Human-readable provider label for UI. */
    private String providerLabel;
    private String status;
    private BigDecimal chargeAmountGhs;
    private UUID clientId;
    private String clientName;
    /** Catalog offering display name when the log row is linked to an offering. */
    private String offeringDisplayName;
}
