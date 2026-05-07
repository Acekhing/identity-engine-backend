package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.ActivityLog;
import com.identityengine.engine.data.entities.ApiKey;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.enums.ApiKeyStatus;
import com.identityengine.engine.data.enums.ClientStatus;
import com.identityengine.engine.dtos.client.ClientResponseDto;
import com.identityengine.engine.dtos.client.CreateClientDto;
import com.identityengine.engine.dtos.client.UpdateClientDto;
import com.identityengine.engine.services.interfaces.IPortalClientService;
import com.identityengine.engine.util.SupportKeyGenerator;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PortalClientServiceImpl implements IPortalClientService {

    private final IUnitOfWork unitOfWork;

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> listMine(UUID portalUserId) {
        return unitOfWork.getClientRepository().findByPortalUser_Id(portalUserId)
                .stream()
                .map(ClientServiceImpl::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDto getMine(UUID portalUserId, UUID clientId) {
        Client client = unitOfWork.getClientRepository()
                .findByIdAndPortalUser_Id(clientId, portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + clientId));
        return ClientServiceImpl.toResponseDto(client);
    }

    @Override
    public ClientResponseDto create(UUID portalUserId, CreateClientDto dto) {
        PortalUser owner = unitOfWork.getPortalUserRepository().findById(portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("Portal user not found"));

        ApiKey apiKey = resolveOwnedActiveKey(portalUserId, dto.getApiKeyId());
        if (apiKey.getClient() != null) {
            throw new IllegalArgumentException("API key is already attached to another app");
        }

        Client client = new Client();
        client.setClientSupportKey(SupportKeyGenerator.forClient(UUID.randomUUID()));
        client.setUserSupportKey(owner.getUserSupportKey());
        client.setName(dto.getName());
        client.setRedirectUri(dto.getRedirectUri());
        client.setPortalUser(owner);
        client.setApiKey(apiKey);
        client.setStatus(ClientStatus.Active);

        Client saved = unitOfWork.getClientRepository().save(client);

        ActivityLog activityLog = new ActivityLog();
        activityLog.setAction("New Client Registered");
        activityLog.setDetail("Client '" + saved.getName() + "' registered by " + owner.getEmail());
        unitOfWork.getActivityLogRepository().save(activityLog);

        unitOfWork.complete();
        return ClientServiceImpl.toResponseDto(saved);
    }

    @Override
    public ClientResponseDto update(UUID portalUserId, UUID clientId, UpdateClientDto dto) {
        Client client = unitOfWork.getClientRepository()
                .findByIdAndPortalUser_Id(clientId, portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + clientId));

        client.setName(dto.getName());
        client.setRedirectUri(dto.getRedirectUri());
        client.setStatus(dto.getStatus());

        ApiKey currentKey = client.getApiKey();
        UUID requestedKeyId = dto.getApiKeyId();

        if (currentKey == null || !currentKey.getId().equals(requestedKeyId)) {
            ApiKey newKey = resolveOwnedActiveKey(portalUserId, requestedKeyId);
            if (newKey.getClient() != null && !newKey.getClient().getId().equals(client.getId())) {
                throw new IllegalArgumentException("API key is already attached to another app");
            }
            client.setApiKey(newKey);
        }

        Client saved = unitOfWork.getClientRepository().save(client);
        unitOfWork.complete();
        return ClientServiceImpl.toResponseDto(saved);
    }

    @Override
    public void delete(UUID portalUserId, UUID clientId) {
        Client client = unitOfWork.getClientRepository()
                .findByIdAndPortalUser_Id(clientId, portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + clientId));
        unitOfWork.getClientRepository().delete(client);
        unitOfWork.complete();
    }

    private ApiKey resolveOwnedActiveKey(UUID portalUserId, UUID apiKeyId) {
        ApiKey apiKey = unitOfWork.getApiKeyRepository()
                .findByIdAndPortalUser_Id(apiKeyId, portalUserId)
                .orElseThrow(() -> new IllegalArgumentException("API key not found or not owned by you"));
        if (apiKey.getStatus() != ApiKeyStatus.Active) {
            throw new IllegalArgumentException("API key is not active");
        }
        return apiKey;
    }
}
