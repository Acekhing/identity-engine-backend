package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.authchallenge.AuthChallengeResponseDto;
import com.identityengine.engine.dtos.authchallenge.CreateAuthChallengeDto;
import com.identityengine.engine.dtos.authchallenge.UpdateAuthChallengeDto;

import java.util.List;
import java.util.UUID;

public interface IAuthChallengeService {

    List<AuthChallengeResponseDto> getAll();

    AuthChallengeResponseDto getById(UUID id);

    AuthChallengeResponseDto create(CreateAuthChallengeDto dto);

    AuthChallengeResponseDto update(UUID id, UpdateAuthChallengeDto dto);

    void delete(UUID id);
}
