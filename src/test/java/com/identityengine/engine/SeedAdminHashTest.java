package com.identityengine.engine;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Keeps Flyway seed hash aligned with login ({@code admin}/{@code admin}). */
class SeedAdminHashTest {

    /** Must match {@code V8__seed_admin_user.sql} / corrective migrations. */
    private static final String SEED_HASH =
            "$2a$10$cXHFiTaTHNyt.SdfwzvPGuFJPY81rULbItYUn4Kd33WRhd7b32GhO";

    @Test
    void seedHashMatchesAdminPassword() {
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        assertTrue(enc.matches("admin", SEED_HASH));
    }
}
