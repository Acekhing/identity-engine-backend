package com.identityengine.engine.data.repositories;

import com.identityengine.engine.data.entities.PortalUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PortalUserRepository extends JpaRepository<PortalUser, UUID> {

    Optional<PortalUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
