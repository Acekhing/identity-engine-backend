package com.identityengine.engine.dtos.client;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateClientDto {

    @NotBlank
    private String name;

    @NotBlank
    private String redirectUri;

    @NotNull
    private UUID apiKeyId;
}
