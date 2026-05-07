package com.identityengine.engine.services.interfaces;

import com.identityengine.engine.dtos.billing.PortalSmsLogItemDto;

import java.util.List;
import java.util.UUID;

public interface IPortalSmsLogService {

    List<PortalSmsLogItemDto> listForPortalUser(UUID portalUserId, int limit);
}
