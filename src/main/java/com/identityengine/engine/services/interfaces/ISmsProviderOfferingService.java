package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.smsoffering.*;

import java.util.List;
import java.util.UUID;

public interface ISmsProviderOfferingService {

    List<PublicSmsProviderOfferingDto> listEnabledForDevelopers();

    List<AdminSmsProviderOfferingResponseDto> listAllForAdmin();

    AdminSmsProviderOfferingResponseDto getForAdmin(UUID id);

    AdminSmsProviderOfferingResponseDto create(CreateSmsProviderOfferingDto dto);

    AdminSmsProviderOfferingResponseDto update(UUID id, UpdateSmsProviderOfferingDto dto);

    void delete(UUID id);
}
