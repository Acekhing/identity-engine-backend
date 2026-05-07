package com.identityengine.engine.dtos.portaluser;

import lombok.Data;

import java.util.UUID;

@Data
public class UpdatePortalAccountSmsPreferenceDto {

    /** Null clears preference (falls back to the platform default Hubtel offering). */
    private UUID preferredSmsOfferingId;
}
