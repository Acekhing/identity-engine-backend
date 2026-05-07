package com.identityengine.engine.data.repositories;

import com.identityengine.engine.data.entities.SmsProviderOffering;
import com.identityengine.engine.data.enums.SmsProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SmsProviderOfferingRepository extends JpaRepository<SmsProviderOffering, UUID> {

    List<SmsProviderOffering> findAllByEnabledTrueOrderByDisplayNameAsc();

    Optional<SmsProviderOffering> findFirstByProviderAndEnabledIsTrueOrderByDisplayNameAsc(SmsProvider provider);
}
