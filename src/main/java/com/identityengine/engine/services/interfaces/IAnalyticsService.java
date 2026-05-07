package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.analytics.*;

import java.util.List;

public interface IAnalyticsService {

    DashboardStatsDto getDashboardStats();

    SmsStatsResponseDto getSmsStats();

    List<DailySignInDto> getDailySignIns();

    List<ActivityLogResponseDto> getRecentActivity();
}
