package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.entities.SmsProviderOffering;
import com.identityengine.engine.dtos.deposit.CreateDepositDto;
import com.identityengine.engine.dtos.deposit.DepositResponseDto;
import com.identityengine.engine.dtos.portaluser.PortalUserResponseDto;
import com.identityengine.engine.dtos.portaluser.UpdatePortalAccountSmsPreferenceDto;
import com.identityengine.engine.services.interfaces.IDepositService;
import com.identityengine.engine.services.interfaces.IPortalAccountService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PortalAccountServiceImpl implements IPortalAccountService {

    private final IUnitOfWork unitOfWork;
    private final IDepositService depositService;

    @Override
    public PortalUserResponseDto updateSmsPreference(UUID portalUserId, UpdatePortalAccountSmsPreferenceDto dto) {
        PortalUser user = unitOfWork.getPortalUserRepository().findById(portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("Portal user not found with id: " + portalUserId));

        if (dto.getPreferredSmsOfferingId() != null) {
            SmsProviderOffering offering = unitOfWork.getSmsProviderOfferingRepository()
                    .findById(dto.getPreferredSmsOfferingId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "SMS provider offering not found with id: " + dto.getPreferredSmsOfferingId()));
            if (!offering.isEnabled()) {
                throw new IllegalArgumentException("SMS provider offering is not enabled");
            }
            user.setPreferredSmsOffering(offering);
        } else {
            user.setPreferredSmsOffering(null);
        }

        PortalUser saved = unitOfWork.getPortalUserRepository().save(user);
        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepositResponseDto> listDeposits(UUID portalUserId) {
        return depositService.listForPortalUser(portalUserId);
    }

    @Override
    public DepositResponseDto recordDeposit(UUID portalUserId, CreateDepositDto dto) {
        return depositService.createForPortalUser(portalUserId, dto);
    }

    private PortalUserResponseDto toResponseDto(PortalUser user) {
        PortalUserResponseDto dto = new PortalUserResponseDto();
        dto.setId(user.getId());
        dto.setUserSupportKey(user.getUserSupportKey());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setRole(user.getRole());
        if (user.getPreferredSmsOffering() != null) {
            dto.setPreferredSmsOfferingId(user.getPreferredSmsOffering().getId());
        }
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
