package com.identityengine.engine.services.implementations;

import com.identityengine.engine.data.dbcontext.IUnitOfWork;
import com.identityengine.engine.data.entities.Client;
import com.identityengine.engine.dtos.billing.PortalBillingSummaryDto;
import com.identityengine.engine.services.interfaces.IPortalBillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortalBillingServiceImpl implements IPortalBillingService {

    private final IUnitOfWork unitOfWork;

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(4);

    @Override
    public PortalBillingSummaryDto getSummaryForPortalUser(UUID portalUserId) {
        BigDecimal deposits = unitOfWork.getDepositRepository().sumCompletedAmountByPortalUserId(portalUserId);
        if (deposits == null) {
            deposits = ZERO;
        }
        deposits = deposits.setScale(4, java.math.RoundingMode.HALF_UP);

        List<Client> clients = unitOfWork.getClientRepository().findByPortalUser_Id(portalUserId);
        List<UUID> clientIds = clients.stream().map(Client::getId).toList();

        BigDecimal spend;
        if (clientIds.isEmpty()) {
            spend = ZERO;
        } else {
            spend = unitOfWork.getSmsLogRepository().sumChargeAmountGhsByClientIdIn(clientIds);
            if (spend == null) {
                spend = ZERO;
            }
            spend = spend.setScale(4, java.math.RoundingMode.HALF_UP);
        }

        BigDecimal balance = deposits.subtract(spend).setScale(4, java.math.RoundingMode.HALF_UP);
        return new PortalBillingSummaryDto(deposits, spend, balance, balance, balance);
    }
}
