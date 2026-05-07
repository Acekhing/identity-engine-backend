package com.identityengine.engine.dtos.authflow;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerifyOtpResponseDto {

    private String redirectUri;
    private String authCode;
    private String state;
}
