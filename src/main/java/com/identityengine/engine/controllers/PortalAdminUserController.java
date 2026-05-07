package com.identityengine.engine.controllers;

import com.identityengine.engine.config.PortalAdminAuth;
import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.user.UserResponseDto;
import com.identityengine.engine.services.interfaces.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/portal/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin users", description = "Cross-tenant user listing (portal JWT + ADMIN role)")
public class PortalAdminUserController {

    private final IUserService userService;

    @GetMapping
    @Operation(summary = "List all users (admin)")
    public ResponseEntity<ApiResponse<List<UserResponseDto>>> listAll(HttpServletRequest request) {
        PortalAdminAuth.requireAdmin(request);
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", userService.getAll()));
    }
}
