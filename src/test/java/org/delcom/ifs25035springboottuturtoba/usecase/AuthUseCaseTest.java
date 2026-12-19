package org.delcom.ifs25035springboottuturtoba.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class AuthUseCaseTest {

    private final RepoPalsu.Pengguna users = new RepoPalsu.Pengguna();
    private final AuthUseCase auth = new AuthUseCase(users);

    @Test
    void registerMenyimpanPenggunaDenganSandiTerenkripsi() throws Exception {
        User user = auth.register("  nadya ", "rahasia123", " Nadya ");

        assertEquals("nadya", user.username());
        assertEquals("Nadya", user.fullName());
        assertEquals(Role.USER, user.role());
        assertFalse("rahasia123".equals(user.passwordHash()));
        assertTrue(PasswordHasher.verify("rahasia123", user.passwordHash()));
    }

    @Test
    void registerMenolakUsernameKosong() {
        assertThrows(ValidationException.class, () -> auth.register(" ", "rahasia123", "Nadya"));
        assertThrows(ValidationException.class, () -> auth.register(null, "rahasia123", "Nadya"));
    }

    @Test
    void registerMenolakSandiPendek() {
        assertThrows(ValidationException.class, () -> auth.register("nadya", "pendek", "Nadya"));
        assertThrows(ValidationException.class, () -> auth.register("nadya", null, "Nadya"));
    }

    @Test
    void registerMenolakNamaKosong() {
        assertThrows(ValidationException.class, () -> auth.register("nadya", "rahasia123", " "));
    }

    @Test
    void registerMenolakUsernameKembar() throws Exception {
        auth.register("nadya", "rahasia123", "Nadya");

        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register("nadya", "rahasia456", "Lain"));
        assertEquals("Username sudah dipakai", e.getMessage());
    }

    @Test
    void loginBerhasilDenganSandiBenar() throws Exception {
        auth.register("nadya", "rahasia123", "Nadya");

        assertEquals("nadya", auth.login(" nadya ", "rahasia123").username());
    }

    @Test
    void loginGagalBilaSandiSalahAtauPenggunaTidakAda() throws Exception {
        auth.register("nadya", "rahasia123", "Nadya");

        assertThrows(ValidationException.class, () -> auth.login("nadya", "salahsalah"));
        assertThrows(ValidationException.class, () -> auth.login("tidakada", "rahasia123"));
    }

    @Test
    void loginMenolakIsianKosong() {
        assertThrows(ValidationException.class, () -> auth.login("", "rahasia123"));
        assertThrows(ValidationException.class, () -> auth.login("nadya", ""));
        assertThrows(ValidationException.class, () -> auth.login("nadya", null));
    }
}