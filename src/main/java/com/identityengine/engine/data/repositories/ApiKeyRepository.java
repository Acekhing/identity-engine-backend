package com.identityengine.engine.data.repositories;

import com.identityengine.engine.data.entities.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    Optional<ApiKey> findByKeyValue(String keyValue);

    List<ApiKey> findByPortalUser_Id(UUID portalUserId);

    Optional<ApiKey> findByIdAndPortalUser_Id(UUID id, UUID portalUserId);

    boolean existsByKeyValue(String keyValue);
}
