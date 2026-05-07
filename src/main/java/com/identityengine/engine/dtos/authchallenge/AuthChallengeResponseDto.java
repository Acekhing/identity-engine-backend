package com.identityengine.engine.dtos.authchallenge;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AuthChallengeResponseDto {

    private UUID id;
    private String phone;
    private String channel;
    private String otpHash;
    private String status;
    private LocalDateTime expiresAt;
    private int attempts;
    private UUID sessionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
