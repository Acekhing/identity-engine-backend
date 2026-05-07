package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.ApiKey;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.enums.ApiKeyStatus;
import com.identityengine.engine.dtos.apikey.ApiKeyResponseDto;
import com.identityengine.engine.dtos.apikey.CreateApiKeyDto;
import com.identityengine.engine.dtos.apikey.RevealedApiKeyResponseDto;
import com.identityengine.engine.services.interfaces.IApiKeyService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ApiKeyServiceImpl implements IApiKeyService {

    private static final String KEY_PREFIX = "ie_live_";
    private static final int RANDOM_BYTES = 24;
    private static final String BASE62_ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final IUnitOfWork unitOfWork;

    @Override
    public RevealedApiKeyResponseDto create(UUID portalUserId, CreateApiKeyDto dto) {
        PortalUser owner = unitOfWork.getPortalUserRepository().findById(portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("Portal user not found"));

        String keyValue = generateUniqueKeyValue();

        ApiKey apiKey = new ApiKey();
        apiKey.setPortalUser(owner);
        apiKey.setName(dto.getName());
        apiKey.setPurpose(dto.getPurpose());
        apiKey.setKeyValue(keyValue);
        apiKey.setStatus(ApiKeyStatus.Active);

        ApiKey saved = unitOfWork.getApiKeyRepository().save(apiKey);
        unitOfWork.complete();

        RevealedApiKeyResponseDto out = new RevealedApiKeyResponseDto();
        out.setId(saved.getId());
        out.setName(saved.getName());
        out.setPurpose(saved.getPurpose());
        out.setKeyValue(saved.getKeyValue());
        out.setKeyPreview(maskKey(saved.getKeyValue()));
        out.setStatus(saved.getStatus());
        out.setCreatedAt(saved.getCreatedAt());
        return out;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApiKeyResponseDto> listMine(UUID portalUserId) {
        return unitOfWork.getApiKeyRepository().findByPortalUser_Id(portalUserId)
                .stream()
                .map(ApiKeyServiceImpl::toResponseDto)
                .toList();
    }

    @Override
    public ApiKeyResponseDto revoke(UUID portalUserId, UUID id) {
        ApiKey apiKey = unitOfWork.getApiKeyRepository()
                .findByIdAndPortalUser_Id(id, portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("API key not found"));

        if (apiKey.getStatus() == ApiKeyStatus.Revoked) {
            return toResponseDto(apiKey);
        }

        Client attachedClient = apiKey.getClient();
        if (attachedClient != null) {
            attachedClient.setApiKey(null);
            unitOfWork.getClientRepository().save(attachedClient);
        }

        apiKey.setStatus(ApiKeyStatus.Revoked);
        apiKey.setRevokedAt(LocalDateTime.now());
        ApiKey saved = unitOfWork.getApiKeyRepository().save(apiKey);
        unitOfWork.complete();

        return toResponseDto(saved);
    }

    @Override
    public void delete(UUID portalUserId, UUID id) {
        ApiKey apiKey = unitOfWork.getApiKeyRepository()
                .findByIdAndPortalUser_Id(id, portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("API key not found"));

        if (apiKey.getStatus() == ApiKeyStatus.Active && apiKey.getClient() != null) {
            throw new IllegalArgumentException(
                    "Cannot delete an active API key that is attached to an app. Revoke it first or detach it.");
        }

        unitOfWork.getApiKeyRepository().delete(apiKey);
        unitOfWork.complete();
    }

    public static ApiKeyResponseDto toResponseDto(ApiKey apiKey) {
        ApiKeyResponseDto dto = new ApiKeyResponseDto();
        dto.setId(apiKey.getId());
        dto.setName(apiKey.getName());
        dto.setPurpose(apiKey.getPurpose());
        dto.setKeyPreview(maskKey(apiKey.getKeyValue()));
        dto.setStatus(apiKey.getStatus());
        dto.setLastUsedAt(apiKey.getLastUsedAt());
        dto.setRevokedAt(apiKey.getRevokedAt());
        dto.setCreatedAt(apiKey.getCreatedAt());
        dto.setUpdatedAt(apiKey.getUpdatedAt());
        Client client = apiKey.getClient();
        if (client != null) {
            dto.setAttachedClientId(client.getId());
            dto.setAttachedClientName(client.getName());
        }
        return dto;
    }

    public static String maskKey(String keyValue) {
        if (keyValue == null || keyValue.length() < 12) {
            return keyValue;
        }
        return keyValue.substring(0, 8) + "..." + keyValue.substring(keyValue.length() - 4);
    }

    private String generateUniqueKeyValue() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String candidate = KEY_PREFIX + randomBase62(RANDOM_BYTES);
            if (!unitOfWork.getApiKeyRepository().existsByKeyValue(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a unique API key after 5 attempts");
    }

    private static String randomBase62(int length) {
        char[] out = new char[length];
        for (int i = 0; i < length; i++) {
            out[i] = BASE62_ALPHABET.charAt(SECURE_RANDOM.nextInt(BASE62_ALPHABET.length()));
        }
        return new String(out);
    }
}
