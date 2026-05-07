package com.identityengine.engine.dtos.apikey;

import com.identityengine.engine.data.enums.ApiKeyStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ApiKeyResponseDto {

    private UUID id;
    private String name;
    private String purpose;
    private String keyPreview;
    private ApiKeyStatus status;
    private UUID attachedClientId;
    private String attachedClientName;
    private LocalDateTime lastUsedAt;
    private LocalDateTime revokedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
