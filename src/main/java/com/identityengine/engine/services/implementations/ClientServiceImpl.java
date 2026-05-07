package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.ApiKey;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.enums.ClientStatus;
import com.identityengine.engine.dtos.client.ClientResponseDto;
import com.identityengine.engine.services.interfaces.IClientService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ClientServiceImpl implements IClientService {

    private final IUnitOfWork unitOfWork;

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> getAll() {
        return unitOfWork.getClientRepository().findAll()
                .stream()
                .map(ClientServiceImpl::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDto getById(UUID id) {
        Client client = unitOfWork.getClientRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + id));
        return toResponseDto(client);
    }

    @Override
    public ClientResponseDto updateStatus(UUID id, ClientStatus status) {
        Client client = unitOfWork.getClientRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + id));
        client.setStatus(status);
        Client saved = unitOfWork.getClientRepository().save(client);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public void delete(UUID id) {
        if (!unitOfWork.getClientRepository().existsById(id)) {
            throw new EntityNotFoundException("Client not found with id: " + id);
        }
        unitOfWork.getClientRepository().deleteById(id);
        unitOfWork.complete();
    }

    public static ClientResponseDto toResponseDto(Client client) {
        ClientResponseDto dto = new ClientResponseDto();
        dto.setId(client.getId());
        dto.setName(client.getName());
        dto.setRedirectUri(client.getRedirectUri());
        dto.setStatus(client.getStatus());
        dto.setCreatedAt(client.getCreatedAt());
        dto.setUpdatedAt(client.getUpdatedAt());
        dto.setClientSupportKey(client.getClientSupportKey());
        dto.setUserSupportKey(client.getUserSupportKey());
        if (client.getPortalUser() != null) {
            dto.setPortalUserId(client.getPortalUser().getId());
        }
        ApiKey apiKey = client.getApiKey();
        if (apiKey != null) {
            dto.setApiKeyId(apiKey.getId());
            dto.setApiKeyName(apiKey.getName());
            dto.setApiKeyPreview(maskKey(apiKey.getKeyValue()));
        }
        return dto;
    }

    public static String maskKey(String keyValue) {
        if (keyValue == null || keyValue.length() < 12) {
            return keyValue;
        }
        return keyValue.substring(0, 8) + "..." + keyValue.substring(keyValue.length() - 4);
    }
}
