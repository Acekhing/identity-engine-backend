package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.data.entities.User;
import com.identityengine.engine.dtos.user.CreateUserDto;
import com.identityengine.engine.dtos.user.UpdateUserDto;
import com.identityengine.engine.dtos.user.UserResponseDto;
import com.identityengine.engine.services.interfaces.IUserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements IUserService {

    private final IUnitOfWork unitOfWork;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getAll() {
        return unitOfWork.getUserRepository().findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getById(UUID id) {
        User user = unitOfWork.getUserRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        return toResponseDto(user);
    }

    @Override
    public UserResponseDto create(CreateUserDto dto) {
        Client client = unitOfWork.getClientRepository().findById(dto.getClientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + dto.getClientId()));

        User user = new User();
        user.setPhone(dto.getPhone());
        user.setCountry(dto.getCountry());
        user.setCountryCode(dto.getCountryCode());
        user.setClient(client);

        User saved = unitOfWork.getUserRepository().save(user);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public UserResponseDto update(UUID id, UpdateUserDto dto) {
        User user = unitOfWork.getUserRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        Client client = unitOfWork.getClientRepository().findById(dto.getClientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found with id: " + dto.getClientId()));

        user.setPhone(dto.getPhone());
        user.setCountry(dto.getCountry());
        user.setCountryCode(dto.getCountryCode());
        user.setClient(client);

        User saved = unitOfWork.getUserRepository().save(user);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public void delete(UUID id) {
        if (!unitOfWork.getUserRepository().existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        unitOfWork.getUserRepository().deleteById(id);
        unitOfWork.complete();
    }

    private UserResponseDto toResponseDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setPhone(user.getPhone());
        dto.setCountry(user.getCountry());
        dto.setCountryCode(user.getCountryCode());
        dto.setVerifiedAt(user.getVerifiedAt());
        dto.setLastLogin(user.getLastLogin());
        dto.setClientId(user.getClient().getId());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
