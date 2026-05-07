package com.identityengine.engine.services.sms;

import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.entities.SmsProviderOffering;
import com.identityengine.engine.data.enums.SmsProvider;
import com.identityengine.engine.data.repositories.ClientRepository;
import com.identityengine.engine.data.repositories.SmsProviderOfferingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsOfferingResolver {

    private final ClientRepository clientRepository;
    private final SmsProviderOfferingRepository smsProviderOfferingRepository;

    public Optional<EffectiveSmsDispatch> resolveForClient(Client client) {
        if (client == null) {
            return resolvePlatformHubtel();
        }
        return resolveForClientId(client.getId());
    }

    public Optional<EffectiveSmsDispatch> resolveForClientId(UUID clientId) {
        if (clientId == null) {
            return resolvePlatformHubtel();
        }
        return clientRepository.findByIdWithPortalSmsPreference(clientId)
                .map(this::resolveLoadedClient)
                .orElseGet(() -> {
                    log.warn("Client {} not found for SMS resolution; trying platform Hubtel default", clientId);
                    return resolvePlatformHubtel();
                });
    }

    private Optional<EffectiveSmsDispatch> resolveLoadedClient(Client client) {
        PortalUser owner = client.getPortalUser();
        if (owner == null) {
            return resolvePlatformHubtel();
        }
        SmsProviderOffering offering = owner.getPreferredSmsOffering();
        if (offering == null) {
            return resolvePlatformHubtel();
        }
        if (!offering.isEnabled()) {
            log.warn(
                    "SMS offering {} is disabled; using platform Hubtel default for portal user {} (client {})",
                    offering.getId(),
                    owner.getId(),
                    client.getId());
            return resolvePlatformHubtel();
        }
        return Optional.of(EffectiveSmsDispatch.fromOffering(offering));
    }

    /** Enabled Hubtel catalog row used when no developer preference applies (or preferred row is disabled). */
    public Optional<EffectiveSmsDispatch> resolvePlatformHubtel() {
        return smsProviderOfferingRepository
                .findFirstByProviderAndEnabledIsTrueOrderByDisplayNameAsc(SmsProvider.HUBTEL)
                .map(EffectiveSmsDispatch::fromOffering);
    }
}
