package com.identityengine.engine.dtos.client;

import com.identityengine.engine.data.enums.ClientStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateClientDto {

    @NotBlank
    private String name;

    @NotBlank
    private String redirectUri;

    @NotNull
    private UUID apiKeyId;

    @NotNull
    private ClientStatus status;
}
