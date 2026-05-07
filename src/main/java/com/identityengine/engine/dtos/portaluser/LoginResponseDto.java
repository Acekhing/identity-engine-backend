package com.identityengine.engine.dtos.portaluser;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDto {

    private String token;
    private PortalUserResponseDto user;
}
