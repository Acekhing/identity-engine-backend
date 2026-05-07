package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.SmsProviderOffering;
import com.identityengine.engine.dtos.smsoffering.*;
import com.identityengine.engine.services.interfaces.ISmsProviderOfferingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class SmsProviderOfferingServiceImpl implements ISmsProviderOfferingService {

    private final IUnitOfWork unitOfWork;

    @Override
    @Transactional(readOnly = true)
    public List<PublicSmsProviderOfferingDto> listEnabledForDevelopers() {
        return unitOfWork.getSmsProviderOfferingRepository().findAllByEnabledTrueOrderByDisplayNameAsc()
                .stream()
                .map(o -> new PublicSmsProviderOfferingDto(
                        o.getId(), o.getDisplayName(), o.getProvider(), o.getPricePerSms()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminSmsProviderOfferingResponseDto> listAllForAdmin() {
        return unitOfWork.getSmsProviderOfferingRepository().findAll()
                .stream()
                .sorted((a, b) -> a.getDisplayName().compareToIgnoreCase(b.getDisplayName()))
                .map(this::toAdminDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminSmsProviderOfferingResponseDto getForAdmin(UUID id) {
        SmsProviderOffering o = unitOfWork.getSmsProviderOfferingRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SMS provider offering not found with id: " + id));
        return toAdminDto(o);
    }

    @Override
    public AdminSmsProviderOfferingResponseDto create(CreateSmsProviderOfferingDto dto) {
        SmsProviderOffering o = new SmsProviderOffering();
        o.setDisplayName(dto.getDisplayName());
        o.setProvider(dto.getProvider());
        o.setAuthScheme(dto.getAuthScheme());
        o.setApiKey(dto.getApiKey());
        o.setEnabled(dto.isEnabled());
        o.setPricePerSms(dto.getPricePerSms());
        SmsProviderOffering saved = unitOfWork.getSmsProviderOfferingRepository().save(o);
        unitOfWork.complete();
        return toAdminDto(saved);
    }

    @Override
    public AdminSmsProviderOfferingResponseDto update(UUID id, UpdateSmsProviderOfferingDto dto) {
        SmsProviderOffering o = unitOfWork.getSmsProviderOfferingRepository().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SMS provider offering not found with id: " + id));
        o.setDisplayName(dto.getDisplayName());
        o.setProvider(dto.getProvider());
        o.setAuthScheme(dto.getAuthScheme());
        o.setApiKey(dto.getApiKey());
        o.setEnabled(dto.isEnabled());
        o.setPricePerSms(dto.getPricePerSms());
        SmsProviderOffering saved = unitOfWork.getSmsProviderOfferingRepository().save(o);
        unitOfWork.complete();
        return toAdminDto(saved);
    }

    @Override
    public void delete(UUID id) {
        if (!unitOfWork.getSmsProviderOfferingRepository().existsById(id)) {
            throw new EntityNotFoundException("SMS provider offering not found with id: " + id);
        }
        unitOfWork.getSmsProviderOfferingRepository().deleteById(id);
        unitOfWork.complete();
    }

    private AdminSmsProviderOfferingResponseDto toAdminDto(SmsProviderOffering o) {
        AdminSmsProviderOfferingResponseDto dto = new AdminSmsProviderOfferingResponseDto();
        dto.setId(o.getId());
        dto.setDisplayName(o.getDisplayName());
        dto.setProvider(o.getProvider());
        dto.setAuthScheme(o.getAuthScheme());
        dto.setApiKey(o.getApiKey());
        dto.setEnabled(o.isEnabled());
        dto.setPricePerSms(o.getPricePerSms());
        dto.setCreatedAt(o.getCreatedAt());
        dto.setUpdatedAt(o.getUpdatedAt());
        return dto;
    }
}
