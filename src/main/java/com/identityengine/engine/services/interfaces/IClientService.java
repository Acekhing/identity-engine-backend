package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.data.enums.ClientStatus;
import com.identityengine.engine.dtos.client.ClientResponseDto;

import java.util.List;
import java.util.UUID;

public interface IClientService {

    List<ClientResponseDto> getAll();

    ClientResponseDto getById(UUID id);

    ClientResponseDto updateStatus(UUID id, ClientStatus status);

    void delete(UUID id);
}
