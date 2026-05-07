package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.authsession.AuthSessionResponseDto;
import com.identityengine.engine.dtos.authsession.CreateAuthSessionDto;
import com.identityengine.engine.dtos.authsession.UpdateAuthSessionDto;

import java.util.List;
import java.util.UUID;

public interface IAuthSessionService {

    List<AuthSessionResponseDto> getAll();

    AuthSessionResponseDto getById(UUID id);

    AuthSessionResponseDto create(CreateAuthSessionDto dto);

    AuthSessionResponseDto update(UUID id, UpdateAuthSessionDto dto);

    void delete(UUID id);
}
