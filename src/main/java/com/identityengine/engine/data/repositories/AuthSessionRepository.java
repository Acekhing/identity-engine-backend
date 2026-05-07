package com.identityengine.engine.data.repositories;

import com.identityengine.engine.data.entities.AuthSession;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {

    @Query("""
            SELECT s FROM AuthSession s
            JOIN s.user u
            WHERE u.client.id = :clientId
            AND u.phone = 'pending'
            AND s.expiresAt > :now
            AND (s.authChallenge IS NULL OR s.authChallenge.status <> 'VERIFIED')
            ORDER BY s.expiresAt DESC
            """)
    List<AuthSession> findReusablePendingSessions(
            @Param("clientId") UUID clientId,
            @Param("now") LocalDateTime now,
            Pageable pageable);
}
