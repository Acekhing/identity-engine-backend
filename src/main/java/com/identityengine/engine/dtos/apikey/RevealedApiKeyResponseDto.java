package com.identityengine.engine.dtos.apikey;

import com.identityengine.engine.data.enums.ApiKeyStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class RevealedApiKeyResponseDto {

    private UUID id;
    private String name;
    private String purpose;
    private String keyValue;
    private String keyPreview;
    private ApiKeyStatus status;
    private LocalDateTime createdAt;
}
