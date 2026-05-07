package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.deposit.CreateDepositDto;
import com.identityengine.engine.dtos.deposit.DepositResponseDto;
import com.identityengine.engine.dtos.portaluser.PortalUserResponseDto;
import com.identityengine.engine.dtos.portaluser.UpdatePortalAccountSmsPreferenceDto;

import java.util.List;
import java.util.UUID;

public interface IPortalAccountService {

    PortalUserResponseDto updateSmsPreference(UUID portalUserId, UpdatePortalAccountSmsPreferenceDto dto);

    List<DepositResponseDto> listDeposits(UUID portalUserId);

    DepositResponseDto recordDeposit(UUID portalUserId, CreateDepositDto dto);
}
