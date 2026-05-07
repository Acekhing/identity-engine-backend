package com.identityengine.engine.dtos.authsession;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CreateAuthSessionDto {

    @NotBlank
    private String redirectUri;

    @NotBlank
    private String state;

    @NotBlank
    private String pkceChallenge;

    @NotNull
    private LocalDateTime expiresAt;

    @NotNull
    private UUID userId;
}
