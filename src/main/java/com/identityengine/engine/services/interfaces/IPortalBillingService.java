package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.billing.PortalBillingSummaryDto;

import java.util.UUID;

public interface IPortalBillingService {

    PortalBillingSummaryDto getSummaryForPortalUser(UUID portalUserId);
}
