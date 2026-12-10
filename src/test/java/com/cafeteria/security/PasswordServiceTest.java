package com.cafeteria.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTest {

    private final PasswordService passwordService = new PasswordService();

    @Test
    void hashYVerificacionFuncionanCorrectamente() {
        String hash = passwordService.hash("Barista2026!");
        assertNotNull(hash);
        assertTrue(passwordService.matches("Barista2026!", hash));
        assertFalse(passwordService.matches("OtraClave", hash));
    }

    @Test
    void verificaHashSemillaDeBaseDeDatos() {
        String seedHash = "$2a$10$HSELU0J/Vs1v1CoRRDtSIOYNKATbuyWAYqTsadVRJS.wiFz4UWEja";
        assertTrue(passwordService.matches("password", seedHash));
    }

    @Test
    void rechazaEntradasInvalidasOCorruptas() {
        assertThrows(IllegalArgumentException.class, () -> passwordService.hash(null));
        assertThrows(IllegalArgumentException.class, () -> passwordService.hash("   "));
        assertFalse(passwordService.matches(null, "hash"));
        assertFalse(passwordService.matches("abc", null));
        assertFalse(passwordService.matches("abc", "   "));
        assertFalse(passwordService.matches("abc", "hash-invalido-no-bcrypt"));
    }
}
