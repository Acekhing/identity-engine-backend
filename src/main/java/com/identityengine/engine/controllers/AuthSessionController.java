package com.identityengine.engine.controllers;

import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.authsession.AuthSessionResponseDto;
import com.identityengine.engine.dtos.authsession.CreateAuthSessionDto;
import com.identityengine.engine.dtos.authsession.UpdateAuthSessionDto;
import com.identityengine.engine.services.interfaces.IAuthSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth-sessions")
@RequiredArgsConstructor
@Tag(name = "Auth Sessions", description = "Authentication session management endpoints")
public class AuthSessionController {

    private final IAuthSessionService authSessionService;

    @GetMapping
    @Operation(summary = "Get all auth sessions")
    public ResponseEntity<ApiResponse<List<AuthSessionResponseDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Auth sessions retrieved successfully", authSessionService.getAll()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an auth session by ID")
    public ResponseEntity<ApiResponse<AuthSessionResponseDto>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Auth session retrieved successfully", authSessionService.getById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a new auth session")
    public ResponseEntity<ApiResponse<AuthSessionResponseDto>> create(@Valid @RequestBody CreateAuthSessionDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Auth session created successfully", authSessionService.create(dto)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing auth session")
    public ResponseEntity<ApiResponse<AuthSessionResponseDto>> update(@PathVariable UUID id, @Valid @RequestBody UpdateAuthSessionDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Auth session updated successfully", authSessionService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an auth session")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        authSessionService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Auth session deleted successfully", null));
    }
}
