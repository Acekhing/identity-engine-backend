package com.identityengine.engine.controllers;

import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.authchallenge.AuthChallengeResponseDto;
import com.identityengine.engine.dtos.authchallenge.CreateAuthChallengeDto;
import com.identityengine.engine.dtos.authchallenge.UpdateAuthChallengeDto;
import com.identityengine.engine.services.interfaces.IAuthChallengeService;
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
@RequestMapping("/api/auth-challenges")
@RequiredArgsConstructor
@Tag(name = "Auth Challenges", description = "Authentication challenge management endpoints")
public class AuthChallengeController {

    private final IAuthChallengeService authChallengeService;

    @GetMapping
    @Operation(summary = "Get all auth challenges")
    public ResponseEntity<ApiResponse<List<AuthChallengeResponseDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Auth challenges retrieved successfully", authChallengeService.getAll()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an auth challenge by ID")
    public ResponseEntity<ApiResponse<AuthChallengeResponseDto>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Auth challenge retrieved successfully", authChallengeService.getById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a new auth challenge")
    public ResponseEntity<ApiResponse<AuthChallengeResponseDto>> create(@Valid @RequestBody CreateAuthChallengeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Auth challenge created successfully", authChallengeService.create(dto)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing auth challenge")
    public ResponseEntity<ApiResponse<AuthChallengeResponseDto>> update(@PathVariable UUID id, @Valid @RequestBody UpdateAuthChallengeDto dto) {
        return ResponseEntity.ok(ApiResponse.success("Auth challenge updated successfully", authChallengeService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an auth challenge")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        authChallengeService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Auth challenge deleted successfully", null));
    }
}
