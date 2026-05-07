package com.identityengine.engine.controllers;

import com.identityengine.engine.config.CurrentPortalUser;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.client.ClientResponseDto;
import com.identityengine.engine.dtos.client.CreateClientDto;
import com.identityengine.engine.dtos.client.UpdateClientDto;
import com.identityengine.engine.services.interfaces.IPortalClientService;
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
@RequestMapping("/api/portal/clients")
@RequiredArgsConstructor
@Tag(name = "Portal Clients", description = "Developer-scoped CRUD for client apps")
public class PortalClientController {

    private final IPortalClientService portalClientService;

    @GetMapping
    @Operation(summary = "List my apps")
    public ResponseEntity<ApiResponse<List<ClientResponseDto>>> listMine(HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(
                ApiResponse.success("Apps retrieved", portalClientService.listMine(me.getId())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one of my apps by ID")
    public ResponseEntity<ApiResponse<ClientResponseDto>> getMine(
            @PathVariable UUID id,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(
                ApiResponse.success("App retrieved", portalClientService.getMine(me.getId(), id)));
    }

    @PostMapping
    @Operation(summary = "Create a new app and attach an existing API key")
    public ResponseEntity<ApiResponse<ClientResponseDto>> create(
            @Valid @RequestBody CreateClientDto dto,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "App created", portalClientService.create(me.getId(), dto)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update one of my apps")
    public ResponseEntity<ApiResponse<ClientResponseDto>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateClientDto dto,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(
                ApiResponse.success("App updated", portalClientService.update(me.getId(), id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete one of my apps")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        portalClientService.delete(me.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("App deleted", null));
    }
}
