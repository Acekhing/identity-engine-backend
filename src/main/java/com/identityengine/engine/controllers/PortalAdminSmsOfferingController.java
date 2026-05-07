package com.identityengine.engine.controllers;

import com.identityengine.engine.config.PortalAdminAuth;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.smsoffering.*;
import com.identityengine.engine.services.interfaces.ISmsProviderOfferingService;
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
@RequestMapping("/api/portal/admin/sms-provider-offerings")
@RequiredArgsConstructor
@Tag(name = "Admin SMS Offerings", description = "Admin-only CRUD for platform SMS provider catalog")
public class PortalAdminSmsOfferingController {

    private final ISmsProviderOfferingService smsProviderOfferingService;

    @GetMapping
    @Operation(summary = "List all SMS provider offerings (admin)")
    public ResponseEntity<ApiResponse<List<AdminSmsProviderOfferingResponseDto>>> listAll(HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        return ResponseEntity.ok(
                ApiResponse.success("SMS offerings retrieved", smsProviderOfferingService.listAllForAdmin()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one SMS provider offering (admin)")
    public ResponseEntity<ApiResponse<AdminSmsProviderOfferingResponseDto>> getById(
            @PathVariable UUID id,
            HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        return ResponseEntity.ok(
                ApiResponse.success("SMS offering retrieved", smsProviderOfferingService.getForAdmin(id)));
    }

    @PostMapping
    @Operation(summary = "Create SMS provider offering (admin)")
    public ResponseEntity<ApiResponse<AdminSmsProviderOfferingResponseDto>> create(
            @Valid @RequestBody CreateSmsProviderOfferingDto dto,
            HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "SMS offering created", smsProviderOfferingService.create(dto)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update SMS provider offering (admin)")
    public ResponseEntity<ApiResponse<AdminSmsProviderOfferingResponseDto>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateSmsProviderOfferingDto dto,
            HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        return ResponseEntity.ok(
                ApiResponse.success("SMS offering updated", smsProviderOfferingService.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete SMS provider offering (admin)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id, HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        smsProviderOfferingService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("SMS offering deleted", null));
    }
}
