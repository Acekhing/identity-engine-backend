package com.identityengine.engine.dtos.authflow;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InitiateAuthDto {

    @NotBlank
    private String apiKey;

    @NotBlank
    private String redirectUri;
}
