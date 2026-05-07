package com.identityengine.engine.controllers;

import com.identityengine.engine.config.PortalAdminAuth;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.client.AdminClientStatusDto;
import com.identityengine.engine.dtos.client.ClientResponseDto;
import com.identityengine.engine.services.interfaces.IClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/portal/admin/clients")
@RequiredArgsConstructor
@Tag(name = "Admin clients", description = "Cross-tenant client management (portal JWT + ADMIN role)")
public class PortalAdminClientController {

    private final IClientService clientService;

    @GetMapping
    @Operation(summary = "List all clients (admin)")
    public ResponseEntity<ApiResponse<List<ClientResponseDto>>> listAll(HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        return ResponseEntity.ok(ApiResponse.success("Clients retrieved successfully", clientService.getAll()));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update client status (admin)")
    public ResponseEntity<ApiResponse<ClientResponseDto>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody AdminClientStatusDto dto,
            HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        return ResponseEntity.ok(
                ApiResponse.success("Client updated successfully", clientService.updateStatus(id, dto.getStatus())));
    }
}
