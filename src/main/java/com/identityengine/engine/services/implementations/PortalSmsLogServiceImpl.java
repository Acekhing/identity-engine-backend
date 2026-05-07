package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.entities.SmsLog;
import com.identityengine.engine.data.entities.SmsProviderOffering;
import com.identityengine.engine.data.enums.SmsProvider;
import com.identityengine.engine.dtos.billing.PortalSmsLogItemDto;
import com.identityengine.engine.services.interfaces.IPortalSmsLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortalSmsLogServiceImpl implements IPortalSmsLogService {

    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 200;

    private final IUnitOfWork unitOfWork;

    @Override
    public List<PortalSmsLogItemDto> listForPortalUser(UUID portalUserId, int limit) {
        int cap = limit <= 0 ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);

        List<Client> clients = unitOfWork.getClientRepository().findByPortalUser_Id(portalUserId);
        if (clients.isEmpty()) {
            return Collections.emptyList();
        }

        List<UUID> clientIds = clients.stream().map(Client::getId).toList();
        var page = unitOfWork.getSmsLogRepository().findByClient_IdIn(
                clientIds,
                PageRequest.of(0, cap, Sort.by(Sort.Direction.DESC, "createdAt")));

        return page.getContent().stream().map(this::toDto).toList();
    }

    private PortalSmsLogItemDto toDto(SmsLog s) {
        SmsProviderOffering offering = s.getSmsProviderOffering();
        String offeringName = offering != null ? offering.getDisplayName() : null;
        return new PortalSmsLogItemDto(
                s.getId(),
                s.getCreatedAt(),
                s.getPhone(),
                s.getProvider(),
                providerLabel(s.getProvider()),
                s.getStatus(),
                s.getChargeAmountGhs(),
                s.getClient().getId(),
                s.getClient().getName(),
                offeringName);
    }

    static String providerLabel(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        try {
            return switch (SmsProvider.valueOf(raw.trim())) {
                case TWILIO -> "Twilio";
                case HUBTEL -> "Hubtel";
                case AFRICAS_TALKING -> "Africas Talking";
            };
        } catch (IllegalArgumentException ignored) {
            return raw.replace('_', ' ');
        }
    }
}
