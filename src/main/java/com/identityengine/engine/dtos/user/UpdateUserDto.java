package com.identityengine.engine.dtos.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateUserDto {

    @NotBlank
    private String phone;

    @NotBlank
    private String country;

    @NotBlank
    private String countryCode;

    @NotNull
    private UUID clientId;
}
