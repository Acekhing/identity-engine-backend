package com.identityengine.engine.dtos.authsession;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AuthSessionResponseDto {

    private UUID id;
    private String redirectUri;
    private String state;
    private String pkceChallenge;
    private LocalDateTime expiresAt;
    private UUID userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
