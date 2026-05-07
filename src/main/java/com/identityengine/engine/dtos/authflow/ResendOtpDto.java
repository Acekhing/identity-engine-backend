package com.identityengine.engine.dtos.authflow;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ResendOtpDto {

    @NotNull
    private UUID sessionId;
}
