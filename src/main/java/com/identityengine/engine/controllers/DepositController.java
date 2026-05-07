package com.identityengine.engine.controllers;

import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.deposit.CreateDepositDto;
import com.identityengine.engine.dtos.deposit.DepositResponseDto;
import com.identityengine.engine.services.interfaces.IDepositService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/deposits")
@RequiredArgsConstructor
@Tag(name = "Deposits", description = "Deposit and billing endpoints (scoped to API key owner)")
public class DepositController {

    private final IDepositService depositService;

    private static UUID portalUserIdFromRequest(HttpServletRequest request) {
        Client client = (Client) request.getAttribute("authenticatedClient");
        if (client == null || client.getPortalUser() == null) {
            throw new EntityNotFoundException("Authenticated client or owner not found");
        }
        return client.getPortalUser().getId();
    }

    @GetMapping
    @Operation(summary = "List deposits for the authenticated API key's developer account")
    public ResponseEntity<ApiResponse<List<DepositResponseDto>>> getAll(HttpServletRequest request) {
        UUID portalUserId = portalUserIdFromRequest(request);
        return ResponseEntity.ok(ApiResponse.success(
                "Deposits retrieved successfully",
                depositService.listForPortalUser(portalUserId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a deposit by ID (must belong to your developer account)")
    public ResponseEntity<ApiResponse<DepositResponseDto>> getById(
            @PathVariable UUID id,
            HttpServletRequest request) {
        UUID portalUserId = portalUserIdFromRequest(request);
        return ResponseEntity.ok(ApiResponse.success(
                "Deposit retrieved successfully",
                depositService.getByIdForPortalUser(id, portalUserId)));
    }

    @PostMapping
    @Operation(summary = "Create a deposit for the authenticated API key's developer account")
    public ResponseEntity<ApiResponse<DepositResponseDto>> create(
            @Valid @RequestBody CreateDepositDto dto,
            HttpServletRequest request) {
        UUID portalUserId = portalUserIdFromRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Deposit created successfully",
                        depositService.createForPortalUser(portalUserId, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a deposit (must belong to your developer account)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id, HttpServletRequest request) {
        UUID portalUserId = portalUserIdFromRequest(request);
        depositService.deleteForPortalUser(id, portalUserId);
        return ResponseEntity.ok(ApiResponse.success("Deposit deleted successfully", null));
    }
}
