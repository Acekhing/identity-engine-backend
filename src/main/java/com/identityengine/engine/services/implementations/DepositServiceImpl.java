package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.ActivityLog;
import com.identityengine.engine.data.entities.Deposit;
import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.enums.DepositStatus;
import com.identityengine.engine.dtos.deposit.CreateDepositDto;
import com.identityengine.engine.dtos.deposit.DepositResponseDto;
import com.identityengine.engine.services.interfaces.IDepositService;
import com.identityengine.engine.services.interfaces.IPortalBillingService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DepositServiceImpl implements IDepositService {

    private static final BigDecimal WELCOME_GHS = new BigDecimal("50.00");

    private final IUnitOfWork unitOfWork;
    private final IPortalBillingService portalBillingService;

    @Override
    @Transactional(readOnly = true)
    public List<DepositResponseDto> listForPortalUser(UUID portalUserId) {
        return unitOfWork.getDepositRepository().findByPortalUser_IdOrderByCreatedAtDesc(portalUserId)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepositResponseDto getByIdForPortalUser(UUID depositId, UUID portalUserId) {
        Deposit deposit = unitOfWork.getDepositRepository().findById(depositId)
                .orElseThrow(() -> new EntityNotFoundException("Deposit not found with id: " + depositId));
        if (!deposit.getPortalUser().getId().equals(portalUserId)) {
            throw new EntityNotFoundException("Deposit not found with id: " + depositId);
        }
        return toResponseDto(deposit);
    }

    @Override
    public DepositResponseDto createForPortalUser(UUID portalUserId, CreateDepositDto dto) {
        PortalUser user = unitOfWork.getPortalUserRepository().findById(portalUserId)
                .orElseThrow(() -> new EntityNotFoundException("Portal user not found with id: " + portalUserId));

        BigDecimal balanceBefore = portalBillingService.getSummaryForPortalUser(portalUserId).getAvailableBalanceGhs();
        if (balanceBefore == null) {
            balanceBefore = BigDecimal.ZERO;
        }
        balanceBefore = balanceBefore.setScale(4, RoundingMode.HALF_UP);
        BigDecimal balanceAfter = balanceBefore.add(dto.getAmount()).setScale(4, RoundingMode.HALF_UP);

        Deposit deposit = new Deposit();
        deposit.setAmount(dto.getAmount());
        deposit.setCurrency(dto.getCurrency() != null ? dto.getCurrency() : "GHS");
        deposit.setStatus(DepositStatus.COMPLETED);
        deposit.setReference(dto.getReference());
        deposit.setPaidAt(LocalDateTime.now());
        deposit.setPortalUser(user);
        deposit.setCurrentBalance(balanceAfter);
        deposit.setAvailableBalance(balanceAfter);

        Deposit saved = unitOfWork.getDepositRepository().save(deposit);

        ActivityLog activityLog = new ActivityLog();
        activityLog.setAction("Deposit Received");
        activityLog.setDetail(saved.getAmount() + " " + saved.getCurrency() + " deposit for developer '" + user.getEmail() + "'");
        unitOfWork.getActivityLogRepository().save(activityLog);

        unitOfWork.complete();
        return toResponseDto(saved);
    }

    @Override
    public DepositResponseDto recordWelcomeBonus(UUID portalUserId) {
        CreateDepositDto dto = new CreateDepositDto();
        dto.setAmount(WELCOME_GHS);
        dto.setCurrency("GHS");
        dto.setReference("WELCOME-" + UUID.randomUUID());
        return createForPortalUser(portalUserId, dto);
    }

    @Override
    public void deleteForPortalUser(UUID depositId, UUID portalUserId) {
        Deposit deposit = unitOfWork.getDepositRepository().findById(depositId)
                .orElseThrow(() -> new EntityNotFoundException("Deposit not found with id: " + depositId));
        if (!deposit.getPortalUser().getId().equals(portalUserId)) {
            throw new EntityNotFoundException("Deposit not found with id: " + depositId);
        }
        unitOfWork.getDepositRepository().delete(deposit);
        unitOfWork.complete();
    }

    private DepositResponseDto toResponseDto(Deposit deposit) {
        DepositResponseDto dto = new DepositResponseDto();
        dto.setId(deposit.getId());
        dto.setAmount(deposit.getAmount());
        dto.setCurrency(deposit.getCurrency());
        dto.setStatus(deposit.getStatus());
        dto.setReference(deposit.getReference());
        dto.setPaidAt(deposit.getPaidAt());
        dto.setPortalUserId(deposit.getPortalUser().getId());
        dto.setCreatedAt(deposit.getCreatedAt());
        dto.setUpdatedAt(deposit.getUpdatedAt());
        dto.setCurrentBalance(deposit.getCurrentBalance());
        dto.setAvailableBalance(deposit.getAvailableBalance());
        return dto;
    }
}
