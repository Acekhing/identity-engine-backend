package com.identityengine.engine.data.repositories;

import com.identityengine.engine.data.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClientRepository extends JpaRepository<Client, UUID> {

    Optional<Client> findByApiKey_KeyValue(String keyValue);

    @Query("""
            SELECT c FROM Client c
            JOIN FETCH c.portalUser pu
            LEFT JOIN FETCH pu.preferredSmsOffering
            JOIN FETCH c.apiKey k
            WHERE k.keyValue = :keyValue
            """)
    Optional<Client> findByApiKey_KeyValueWithPortalSmsPreference(@Param("keyValue") String keyValue);

    @Query("""
            SELECT c FROM Client c
            JOIN FETCH c.portalUser pu
            LEFT JOIN FETCH pu.preferredSmsOffering
            WHERE c.id = :id
            """)
    Optional<Client> findByIdWithPortalSmsPreference(@Param("id") UUID id);

    List<Client> findByPortalUser_Id(UUID portalUserId);

    Optional<Client> findByIdAndPortalUser_Id(UUID id, UUID portalUserId);

    Optional<Client> findByApiKey_Id(UUID apiKeyId);
}
