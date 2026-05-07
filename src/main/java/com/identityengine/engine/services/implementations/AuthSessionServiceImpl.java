package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.AuthSession;
import com.identityengine.engine.data.entities.User;
import com.identityengine.engine.dtos.authsession.AuthSessionResponseDto;
import com.identityengine.engine.dtos.authsession.CreateAuthSessionDto;
import com.identityengine.engine.dtos.authsession.UpdateAuthSessionDto;
import com.identityengine.engine.services.interfaces.IAuthSessionService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthSessionServiceImpl implements IAuthSessionService {

    private final IUnitOfWork unitOfWork;

    @Override
    @Transactional(readOnly = true)
    public List<AuthSessionResponseDto> getAll() {
        return unitOfWork.getAuthSessionRepository().findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthSessionResponseDto getById(UUID id) {
        AuthSession session = unitOfWork.getAuthSessionRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AuthSession not found with id: " + id));
        return toResponseDto(session);
    }

    @Override
    public AuthSessionResponseDto create(CreateAuthSessionDto dto) {
        User user = unitOfWork.getUserRepository().findById(dto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + dto.getUserId()));

        AuthSession session = new AuthSession();
        session.setRedirectUri(dto.getRedirectUri());
        session.setState(dto.getState());
        session.setPkceChallenge(dto.getPkceChallenge());
        session.setExpiresAt(dto.getExpiresAt());
        session.setUser(user);

        AuthSession saved = unitOfWork.getAuthSessionRepository().save(session);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public AuthSessionResponseDto update(UUID id, UpdateAuthSessionDto dto) {
        AuthSession session = unitOfWork.getAuthSessionRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("AuthSession not found with id: " + id));

        User user = unitOfWork.getUserRepository().findById(dto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + dto.getUserId()));

        session.setRedirectUri(dto.getRedirectUri());
        session.setState(dto.getState());
        session.setPkceChallenge(dto.getPkceChallenge());
        session.setExpiresAt(dto.getExpiresAt());
        session.setUser(user);

        AuthSession saved = unitOfWork.getAuthSessionRepository().save(session);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public void delete(UUID id) {
        if (!unitOfWork.getAuthSessionRepository().existsById(id)) {
            throw new EntityNotFoundException("AuthSession not found with id: " + id);
        }
        unitOfWork.getAuthSessionRepository().deleteById(id);
        unitOfWork.complete();
    }

    private AuthSessionResponseDto toResponseDto(AuthSession session) {
        AuthSessionResponseDto dto = new AuthSessionResponseDto();
        dto.setId(session.getId());
        dto.setRedirectUri(session.getRedirectUri());
        dto.setState(session.getState());
        dto.setPkceChallenge(session.getPkceChallenge());
        dto.setExpiresAt(session.getExpiresAt());
        dto.setUserId(session.getUser().getId());
        dto.setCreatedAt(session.getCreatedAt());
        dto.setUpdatedAt(session.getUpdatedAt());
        return dto;
    }
}
