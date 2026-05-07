package com.identityengine.engine.config;

import com.identityengine.engine.data.entities.PortalUser;
import com.identityengine.engine.data.enums.PortalUserRole;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class PortalAdminAuth {

    private PortalAdminAuth() {
    }

    public static PortalUser requireAdmin(HttpServletRequest request) {
        PortalUser user = CurrentPortalUser.from(request);
        if (user.getRole() != PortalUserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin role required");
        }
        return user;
    }
}
