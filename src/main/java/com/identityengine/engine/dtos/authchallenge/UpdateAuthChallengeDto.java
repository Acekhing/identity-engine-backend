package com.identityengine.engine.dtos.authchallenge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class UpdateAuthChallengeDto {

    @NotBlank
    private String phone;

    @NotBlank
    private String channel;

    @NotBlank
    private String otpHash;

    @NotBlank
    private String status;

    @NotNull
    private LocalDateTime expiresAt;

    private int attempts;

    @NotNull
    private UUID sessionId;
}
