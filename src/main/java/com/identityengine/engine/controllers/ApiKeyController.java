package com.identityengine.engine.controllers;

import com.identityengine.engine.config.CurrentPortalUser;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.apikey.ApiKeyResponseDto;
import com.identityengine.engine.dtos.apikey.CreateApiKeyDto;
import com.identityengine.engine.dtos.apikey.RevealedApiKeyResponseDto;
import com.identityengine.engine.services.interfaces.IApiKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/portal/api-keys")
@RequiredArgsConstructor
@Tag(name = "API Keys", description = "Developer API key management")
public class ApiKeyController {

    private final IApiKeyService apiKeyService;

    @PostMapping
    @Operation(summary = "Create a new API key (full key value is only returned here)")
    public ResponseEntity<ApiResponse<RevealedApiKeyResponseDto>> create(
            @Valid @RequestBody CreateApiKeyDto dto,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "API key created", apiKeyService.create(me.getId(), dto)));
    }

    @GetMapping
    @Operation(summary = "List my API keys")
    public ResponseEntity<ApiResponse<List<ApiKeyResponseDto>>> listMine(HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(ApiResponse.success("API keys retrieved", apiKeyService.listMine(me.getId())));
    }

    @PostMapping("/{id}/revoke")
    @Operation(summary = "Revoke an API key")
    public ResponseEntity<ApiResponse<ApiKeyResponseDto>> revoke(
            @PathVariable UUID id,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(ApiResponse.success("API key revoked", apiKeyService.revoke(me.getId(), id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an API key")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        apiKeyService.delete(me.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("API key deleted", null));
    }
}
