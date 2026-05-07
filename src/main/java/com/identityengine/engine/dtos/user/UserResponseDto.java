package com.identityengine.engine.dtos.user;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class UserResponseDto {

    private UUID id;
    private String phone;
    private String country;
    private String countryCode;
    private LocalDateTime verifiedAt;
    private LocalDateTime lastLogin;
    private UUID clientId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
