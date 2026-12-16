package org.delcom.ifs25035springboottuturtoba.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    @Test
    void hashBisaDiverifikasiDanBerbedaDariTeksAsli() {
        String hash = PasswordHasher.hash("rahasia123");
        assertNotEquals("rahasia123", hash);
        assertTrue(PasswordHasher.verify("rahasia123", hash));
        assertFalse(PasswordHasher.verify("salah", hash));
    }

    @Test
    void passwordSamaMenghasilkanHashBerbedaKarenaGaram() {
        assertNotEquals(PasswordHasher.hash("sama"), PasswordHasher.hash("sama"));
    }
}
