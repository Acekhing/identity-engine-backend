package com.identityengine.engine.controllers;

import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.client.ClientResponseDto;
import com.identityengine.engine.services.interfaces.IClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Cross-tenant client lookup (admin/internal). Use /api/portal/clients for developer-scoped CRUD.")
public class ClientController {

    private final IClientService clientService;

    @GetMapping
    @Operation(summary = "Get all clients (cross-tenant)")
    public ResponseEntity<ApiResponse<List<ClientResponseDto>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Clients retrieved successfully", clientService.getAll()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a client by ID")
    public ResponseEntity<ApiResponse<ClientResponseDto>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Client retrieved successfully", clientService.getById(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a client")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        clientService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Client deleted successfully", null));
    }
}
