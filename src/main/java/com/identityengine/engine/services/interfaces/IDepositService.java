package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.deposit.CreateDepositDto;
import com.identityengine.engine.dtos.deposit.DepositResponseDto;

import java.util.List;
import java.util.UUID;

public interface IDepositService {

    List<DepositResponseDto> listForPortalUser(UUID portalUserId);

    DepositResponseDto getByIdForPortalUser(UUID depositId, UUID portalUserId);

    DepositResponseDto createForPortalUser(UUID portalUserId, CreateDepositDto dto);

    /** One-time welcome credit for new developer accounts (50 GHS). */
    DepositResponseDto recordWelcomeBonus(UUID portalUserId);

    void deleteForPortalUser(UUID depositId, UUID portalUserId);
}
