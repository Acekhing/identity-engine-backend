package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.ActivityLog;
import com.identityengine.engine.dtos.analytics.*;
import com.identityengine.engine.services.interfaces.IAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements IAnalyticsService {

    private final IUnitOfWork unitOfWork;

    @Override
    public DashboardStatsDto getDashboardStats() {
        long totalClients = unitOfWork.getClientRepository().count();
        long totalUsers = unitOfWork.getUserRepository().count();
        long totalSmsSent = unitOfWork.getSmsLogRepository().count();
        var totalRevenue = unitOfWork.getDepositRepository().sumCompletedAmount();

        return DashboardStatsDto.builder()
                .totalClients(totalClients)
                .totalUsers(totalUsers)
                .totalSmsSent(totalSmsSent)
                .totalRevenue(totalRevenue)
                .build();
    }

    @Override
    public SmsStatsResponseDto getSmsStats() {
        long total = unitOfWork.getSmsLogRepository().count();
        long delivered = unitOfWork.getSmsLogRepository().countByStatus("SENT");
        long failed = unitOfWork.getSmsLogRepository().countByStatus("FAILED");

        return SmsStatsResponseDto.builder()
                .total(total)
                .delivered(delivered)
                .failed(failed)
                .build();
    }

    @Override
    public List<DailySignInDto> getDailySignIns() {
        LocalDateTime since = LocalDateTime.now().minusDays(7);
        List<Object[]> rows = unitOfWork.getSmsLogRepository().countPerDaySince(since);

        return rows.stream()
                .map(row -> DailySignInDto.builder()
                        .day((String) row[0])
                        .count(((Number) row[1]).longValue())
                        .build())
                .toList();
    }

    @Override
    public List<ActivityLogResponseDto> getRecentActivity() {
        List<ActivityLog> logs = unitOfWork.getActivityLogRepository().findTop20ByOrderByCreatedAtDesc();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        return logs.stream()
                .map(log -> ActivityLogResponseDto.builder()
                        .action(log.getAction())
                        .detail(log.getDetail())
                        .time(log.getCreatedAt().format(formatter))
                        .build())
                .toList();
    }
}
