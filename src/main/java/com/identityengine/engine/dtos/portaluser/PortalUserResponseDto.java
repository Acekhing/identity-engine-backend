package com.identityengine.engine.dtos.portaluser;

import com.identityengine.engine.data.enums.PortalUserRole;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class PortalUserResponseDto {

    private UUID id;
    private String userSupportKey;
    private String email;
    private String name;
    private PortalUserRole role;
    private UUID preferredSmsOfferingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
