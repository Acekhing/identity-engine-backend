package com.identityengine.engine.dtos.authflow;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class InitiateAuthResponseDto {

    private UUID sessionId;
    private String authUrl;
}
