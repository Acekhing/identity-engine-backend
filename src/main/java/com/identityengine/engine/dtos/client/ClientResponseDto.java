package com.identityengine.engine.dtos.client;

import com.identityengine.engine.data.enums.ClientStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class ClientResponseDto {

    private UUID id;
    private String clientSupportKey;
    private String userSupportKey;
    private String name;
    private String redirectUri;
    private UUID apiKeyId;
    private String apiKeyName;
    private String apiKeyPreview;
    private UUID portalUserId;
    private ClientStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
