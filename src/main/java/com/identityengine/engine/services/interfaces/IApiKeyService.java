package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.apikey.ApiKeyResponseDto;
import com.identityengine.engine.dtos.apikey.CreateApiKeyDto;
import com.identityengine.engine.dtos.apikey.RevealedApiKeyResponseDto;

import java.util.List;
import java.util.UUID;

public interface IApiKeyService {

    RevealedApiKeyResponseDto create(UUID portalUserId, CreateApiKeyDto dto);

    List<ApiKeyResponseDto> listMine(UUID portalUserId);

    ApiKeyResponseDto revoke(UUID portalUserId, UUID id);

    void delete(UUID portalUserId, UUID id);
}
