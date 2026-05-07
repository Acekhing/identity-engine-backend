package com.identityengine.engine.controllers;

import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.portaluser.LoginPortalUserDto;
import com.identityengine.engine.dtos.portaluser.LoginResponseDto;
import com.identityengine.engine.dtos.portaluser.PortalUserResponseDto;
import com.identityengine.engine.dtos.portaluser.RegisterPortalUserDto;
import com.identityengine.engine.services.interfaces.IPortalAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/portal")
@RequiredArgsConstructor
@Tag(name = "Portal Auth", description = "Developer portal authentication")
public class PortalAuthController {

    private final IPortalAuthService portalAuthService;

    @PostMapping("/register")
    @Operation(summary = "Register a new developer account")
    public ResponseEntity<ApiResponse<PortalUserResponseDto>> register(@Valid @RequestBody RegisterPortalUserDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Registration successful", portalAuthService.register(dto)));
    }

    @PostMapping("/login")
    @Operation(summary = "Login to the developer portal")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(@Valid @RequestBody LoginPortalUserDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", portalAuthService.login(dto)));
    }
}
