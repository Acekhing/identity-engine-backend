package com.identityengine.engine.controllers;

import com.identityengine.engine.config.CurrentPortalUser;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.deposit.CreateDepositDto;
import com.identityengine.engine.dtos.deposit.DepositResponseDto;
import com.identityengine.engine.dtos.portaluser.PortalUserResponseDto;
import com.identityengine.engine.dtos.portaluser.UpdatePortalAccountSmsPreferenceDto;
import com.identityengine.engine.services.interfaces.IPortalAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/account")
@RequiredArgsConstructor
@Tag(name = "Portal Account", description = "Developer account settings")
public class PortalAccountController {

    private final IPortalAccountService portalAccountService;

    @GetMapping("/deposits")
    @Operation(summary = "List deposits for your developer account")
    public ResponseEntity<ApiResponse<List<DepositResponseDto>>> listDeposits(HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(ApiResponse.success(
                "Deposits retrieved",
                portalAccountService.listDeposits(me.getId())));
    }

    @PostMapping("/deposits")
    @Operation(summary = "Record a completed deposit for your developer account")
    public ResponseEntity<ApiResponse<DepositResponseDto>> recordDeposit(
            @Valid @RequestBody CreateDepositDto dto,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Deposit recorded",
                        portalAccountService.recordDeposit(me.getId(), dto)));
    }

    @PutMapping("/sms-preference")
    @Operation(summary = "Set preferred SMS provider offering for your account (null = platform Hubtel default); applies to all your apps")
    public ResponseEntity<ApiResponse<PortalUserResponseDto>> updateSmsPreference(
            @RequestBody UpdatePortalAccountSmsPreferenceDto dto,
            HttpServletRequest request) {
        PortalUser me = CurrentPortalUser.from(request);
        return ResponseEntity.ok(ApiResponse.success(
                "SMS preference updated",
                portalAccountService.updateSmsPreference(me.getId(), dto)));
    }
}
