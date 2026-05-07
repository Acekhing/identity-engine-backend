package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.client.ClientResponseDto;
import com.identityengine.engine.dtos.client.CreateClientDto;
import com.identityengine.engine.dtos.client.UpdateClientDto;

import java.util.List;
import java.util.UUID;

public interface IPortalClientService {

    List<ClientResponseDto> listMine(UUID portalUserId);

    ClientResponseDto getMine(UUID portalUserId, UUID clientId);

    ClientResponseDto create(UUID portalUserId, CreateClientDto dto);

    ClientResponseDto update(UUID portalUserId, UUID clientId, UpdateClientDto dto);

    void delete(UUID portalUserId, UUID clientId);
}
