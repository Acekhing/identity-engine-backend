package com.identityengine.engine.services.implementations;

import com.identityengine.engine.config.JwtUtil;
import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.enums.PortalUserRole;
import com.identityengine.engine.dtos.portaluser.LoginPortalUserDto;
import com.identityengine.engine.dtos.portaluser.LoginResponseDto;
import com.identityengine.engine.dtos.portaluser.PortalUserResponseDto;
import com.identityengine.engine.dtos.portaluser.RegisterPortalUserDto;
import com.identityengine.engine.services.interfaces.IDepositService;
import com.identityengine.engine.services.interfaces.IPortalAuthService;
import com.identityengine.engine.util.SupportKeyGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PortalAuthServiceImpl implements IPortalAuthService {

    private final IUnitOfWork unitOfWork;
    private final JwtUtil jwtUtil;
    private final IDepositService depositService;

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Override
    public PortalUserResponseDto register(RegisterPortalUserDto dto) {
        if (unitOfWork.getPortalUserRepository().existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        PortalUser user = new PortalUser();
        // Do not setId: non-null id makes save() use merge() and fails on insert (0 rows updated).
        user.setUserSupportKey(SupportKeyGenerator.forPortalUser(UUID.randomUUID()));
        user.setEmail(dto.getEmail());
        user.setPasswordHash(PASSWORD_ENCODER.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setRole(PortalUserRole.DEVELOPER);

        PortalUser saved = unitOfWork.getPortalUserRepository().save(user);
        unitOfWork.complete();

        depositService.recordWelcomeBonus(saved.getId());

        return toResponseDto(saved);
    }

    @Override
    public LoginResponseDto login(LoginPortalUserDto dto) {
        PortalUser user = unitOfWork.getPortalUserRepository().findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!PASSWORD_ENCODER.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return new LoginResponseDto(token, toResponseDto(user));
    }

    private PortalUserResponseDto toResponseDto(PortalUser user) {
        PortalUserResponseDto dto = new PortalUserResponseDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setRole(user.getRole());
        dto.setUserSupportKey(user.getUserSupportKey());
        if (user.getPreferredSmsOffering() != null) {
            dto.setPreferredSmsOfferingId(user.getPreferredSmsOffering().getId());
        }
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
