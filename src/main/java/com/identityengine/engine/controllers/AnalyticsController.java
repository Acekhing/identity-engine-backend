package com.identityengine.engine.controllers;

import com.identityengine.engine.dtos.ApiResponse;
import com.identityengine.engine.dtos.analytics.*;
import com.identityengine.engine.services.interfaces.IAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Platform analytics and dashboard stats")
public class AnalyticsController {

    private final IAnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<ApiResponse<DashboardStatsDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard stats retrieved", analyticsService.getDashboardStats()));
    }

    @GetMapping("/sms-stats")
    @Operation(summary = "Get SMS delivery statistics")
    public ResponseEntity<ApiResponse<SmsStatsResponseDto>> getSmsStats() {
        return ResponseEntity.ok(ApiResponse.success("SMS stats retrieved", analyticsService.getSmsStats()));
    }

    @GetMapping("/daily-signins")
    @Operation(summary = "Get daily sign-in counts for the last 7 days")
    public ResponseEntity<ApiResponse<List<DailySignInDto>>> getDailySignIns() {
        return ResponseEntity.ok(ApiResponse.success("Daily sign-ins retrieved", analyticsService.getDailySignIns()));
    }

    @GetMapping("/recent-activity")
    @Operation(summary = "Get recent platform activity")
    public ResponseEntity<ApiResponse<List<ActivityLogResponseDto>>> getRecentActivity() {
        return ResponseEntity.ok(ApiResponse.success("Recent activity retrieved", analyticsService.getRecentActivity()));
    }
}
