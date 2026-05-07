package com.identityengine.engine.dtos.authflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class VerifyOtpDto {

    @NotNull
    private UUID sessionId;

    @NotBlank
    private String otp;
}
