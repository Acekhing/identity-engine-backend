package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.user.CreateUserDto;
import com.identityengine.engine.dtos.user.UpdateUserDto;
import com.identityengine.engine.dtos.user.UserResponseDto;

import java.util.List;
import java.util.UUID;

public interface IUserService {

    List<UserResponseDto> getAll();

    UserResponseDto getById(UUID id);

    UserResponseDto create(CreateUserDto dto);

    UserResponseDto update(UUID id, UpdateUserDto dto);

    void delete(UUID id);
}
