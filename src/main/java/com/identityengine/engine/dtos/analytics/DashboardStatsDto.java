package com.identityengine.engine.dtos.analytics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalClients;
    private long totalUsers;
    private long totalSmsSent;
    private BigDecimal totalRevenue;
}
