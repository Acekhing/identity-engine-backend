package com.identityengine.engine.util;

import java.util.UUID;

public final class SupportKeyGenerator {

    private SupportKeyGenerator() {}

    public static String forPortalUser(UUID id) {
        return "DEV-" + hex12(id);
    }

    public static String forClient(UUID id) {
        return "APP-" + hex12(id);
    }

    private static String hex12(UUID id) {
        return id.toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
