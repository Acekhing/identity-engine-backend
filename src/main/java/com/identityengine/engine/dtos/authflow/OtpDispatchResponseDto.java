package com.identityengine.engine.dtos.authflow;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Returned after OTP is generated and queued for SMS. {@link #mockOtp} is always null (SMS only).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpDispatchResponseDto {

    @Schema(description = "Reserved for compatibility; always null", nullable = true)
    private String mockOtp;
}
