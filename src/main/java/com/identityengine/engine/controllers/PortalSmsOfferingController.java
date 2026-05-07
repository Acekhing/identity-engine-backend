package com.identityengine.engine.controllers;

import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.smsoffering.PublicSmsProviderOfferingDto;
import com.identityengine.engine.services.interfaces.ISmsProviderOfferingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/sms-provider-offerings")
@RequiredArgsConstructor
@Tag(name = "Portal SMS Offerings", description = "Developer: list enabled SMS provider offerings (no secrets)")
public class PortalSmsOfferingController {

    private final ISmsProviderOfferingService smsProviderOfferingService;

    @GetMapping
    @Operation(summary = "List enabled SMS provider offerings for selection")
    public ResponseEntity<ApiResponse<List<PublicSmsProviderOfferingDto>>> listEnabled() {
        return ResponseEntity.ok(
                ApiResponse.success("SMS offerings retrieved", smsProviderOfferingService.listEnabledForDevelopers()));
    }
}
