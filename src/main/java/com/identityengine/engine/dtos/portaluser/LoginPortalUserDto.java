package com.identityengine.engine.dtos.portaluser;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginPortalUserDto {

    @NotBlank
    private String email;

    @NotBlank
    private String password;
}
