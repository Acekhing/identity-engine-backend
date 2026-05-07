package com.identityengine.engine.config;

import com.identityengine.engine.data.entities.PortalUser;
import jakarta.servlet.http.HttpServletRequest;

public final class CurrentPortalUser {

    private CurrentPortalUser() {
    }

    public static PortalUser from(HttpServletRequest request) {
        Object attr = request.getAttribute(PortalJwtFilter.CURRENT_PORTAL_USER_ATTR);
        if (!(attr instanceof PortalUser portalUser)) {
            throw new IllegalStateException(
                    "No authenticated portal user on request. Did the PortalJwtFilter run?");
        }
        return portalUser;
    }
}
