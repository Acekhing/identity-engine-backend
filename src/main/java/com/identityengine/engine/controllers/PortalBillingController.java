package com.identityengine.engine.controllers;

import com.identityengine.engine.config.CurrentPortalUser;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.billing.PortalBillingSummaryDto;
import com.identityengine.engine.services.interfaces.IPortalBillingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/billing")
@RequiredArgsConstructor
@Tag(name = "Portal Billing", description = "Developer billing summary (deposits vs SMS usage)")
public class PortalBillingController {

    private final IPortalBillingService portalBillingService;

    @GetMapping("/summary")
    @Operation(summary = "Credits from completed deposits minus successful SMS charges (all apps you own)")
    public ResponseEntity<ApiResponse<PortalBillingSummaryDto>> summary(HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(ApiResponse.success(
                "Billing summary retrieved",
                portalBillingService.getSummaryForPortalUser(me.getId())));
    }
}
