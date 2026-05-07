package com.identityengine.engine.controllers;

import com.identityengine.engine.config.CurrentPortalUser;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.billing.PortalSmsLogItemDto;
import com.identityengine.engine.services.interfaces.IPortalSmsLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/sms-logs")
@RequiredArgsConstructor
@Tag(name = "Portal SMS logs", description = "SMS send history for apps you own")
public class PortalSmsLogController {

    private final IPortalSmsLogService portalSmsLogService;

    @GetMapping
    @Operation(summary = "Recent SMS activity across your client apps (newest first)")
    public ResponseEntity<ApiResponse<List<PortalSmsLogItemDto>>> list(
            HttpServletRequest request,
            @RequestParam(defaultValue = "50") int limit) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(ApiResponse.success(
                "SMS logs retrieved",
                portalSmsLogService.listForPortalUser(me.getId(), limit)));
    }
}
