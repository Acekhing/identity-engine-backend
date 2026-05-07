package com.identityengine.engine.controllers;

import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.authflow.*;
import com.identityengine.engine.services.interfaces.IAuthFlowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth Flow", description = "OTP authentication flow endpoints")
public class AuthFlowController {

    private final IAuthFlowService authFlowService;

    @PostMapping("/initiate")
    @Operation(summary = "Initiate an authentication session")
    public ResponseEntity<ApiResponse<InitiateAuthResponseDto>> initiate(@Valid @RequestBody InitiateAuthDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Auth session initiated", authFlowService.initiateAuth(dto)));
    }

    @PostMapping("/submit-phone")
    @Operation(summary = "Submit phone number for OTP")
    public ResponseEntity<ApiResponse<OtpDispatchResponseDto>> submitPhone(@Valid @RequestBody SubmitPhoneDto dto) {
        OtpDispatchResponseDto data = authFlowService.submitPhone(dto);
        return ResponseEntity.ok(ApiResponse.success("OTP sent successfully", data));
    }

    @PostMapping("/verify")
    @Operation(summary = "Verify OTP and complete authentication")
    public ResponseEntity<ApiResponse<VerifyOtpResponseDto>> verify(@Valid @RequestBody VerifyOtpDto dto) {
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully", authFlowService.verifyOtp(dto)));
    }

    @PostMapping("/resend")
    @Operation(summary = "Resend OTP")
    public ResponseEntity<ApiResponse<OtpDispatchResponseDto>> resend(@Valid @RequestBody ResendOtpDto dto) {
        OtpDispatchResponseDto data = authFlowService.resendOtp(dto);
        return ResponseEntity.ok(ApiResponse.success("OTP resent successfully", data));
    }
}
