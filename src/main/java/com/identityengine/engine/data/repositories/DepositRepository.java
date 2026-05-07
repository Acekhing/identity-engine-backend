package com.identityengine.engine.data.repositories;

import com.identityengine.engine.data.entities.Deposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface DepositRepository extends JpaRepository<Deposit, UUID> {

    List<Deposit> findByPortalUser_IdOrderByCreatedAtDesc(UUID portalUserId);

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Deposit d WHERE d.status = 'COMPLETED'")
    BigDecimal sumCompletedAmount();

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Deposit d WHERE d.status = 'COMPLETED' AND d.portalUser.id = :portalUserId")
    BigDecimal sumCompletedAmountByPortalUserId(@Param("portalUserId") UUID portalUserId);
}
