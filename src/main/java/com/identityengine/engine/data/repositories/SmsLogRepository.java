package com.identityengine.engine.data.repositories;

import com.identityengine.engine.data.entities.SmsLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface SmsLogRepository extends JpaRepository<SmsLog, UUID> {

    long countByStatus(String status);

    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT FUNCTION('TO_CHAR', s.createdAt, 'Dy') AS day, COUNT(s) AS cnt " +
           "FROM SmsLog s WHERE s.createdAt >= :since " +
           "GROUP BY FUNCTION('TO_CHAR', s.createdAt, 'Dy'), FUNCTION('DATE', s.createdAt) " +
           "ORDER BY FUNCTION('DATE', s.createdAt)")
    List<Object[]> countPerDaySince(LocalDateTime since);

    @Query("SELECT COALESCE(SUM(s.chargeAmountGhs), 0) FROM SmsLog s WHERE s.client.id IN :clientIds AND s.chargeAmountGhs IS NOT NULL")
    BigDecimal sumChargeAmountGhsByClientIdIn(@Param("clientIds") List<UUID> clientIds);

    @EntityGraph(attributePaths = {"client", "smsProviderOffering"})
    Page<SmsLog> findByClient_IdIn(Collection<UUID> clientIds, Pageable pageable);
}
