package com.identityengine.engine.dtos.authflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class SubmitPhoneDto {

    @NotNull
    private UUID sessionId;

    @NotBlank
    private String phone;

    @NotBlank
    private String countryCode;

    @NotBlank
    private String country;
}
