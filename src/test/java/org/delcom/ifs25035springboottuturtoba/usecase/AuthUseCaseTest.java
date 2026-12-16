package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthUseCaseTest {

    private final FakeUserRepository repo = new FakeUserRepository();
    private final AuthUseCase auth = new AuthUseCase(repo);

    private void registerGagal(String username, String password, String nama, String pesan) {
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register(username, password, nama));
        assertEquals(pesan, e.getMessage());
    }

    @Test
    void registerMenolakDataTidakValid() {
        registerGagal(null, "password123", "Budi", "Username tidak boleh kosong");
        registerGagal("  ", "password123", "Budi", "Username tidak boleh kosong");
        registerGagal("budi", null, "Budi", "Password minimal 8 karakter");
        registerGagal("budi", "pendek", "Budi", "Password minimal 8 karakter");
        registerGagal("budi", "password123", null, "Nama lengkap tidak boleh kosong");
        registerGagal("budi", "password123", " ", "Nama lengkap tidak boleh kosong");
    }

    @Test
    void registerMenyimpanUserDenganPasswordTerhash() throws DomainException {
        User user = auth.register("  budi ", "password123", " Budi S ");

        assertEquals("budi", user.getUsername());
        assertEquals("Budi S", user.getFullName());
        assertEquals(Role.USER, user.getRole());
        assertNotEquals("password123", user.getPasswordHash());
        assertTrue(PasswordHasher.verify("password123", user.getPasswordHash()));
    }

    @Test
    void registerMenolakUsernameYangSudahDipakai() throws DomainException {
        auth.register("budi", "password123", "Budi");
        registerGagal("budi", "password456", "Budi Lain", "Username sudah dipakai");
    }

    @Test
    void loginMenolakMasukanKosong() {
        assertThrows(ValidationException.class, () -> auth.login(null, "x"));
        assertThrows(ValidationException.class, () -> auth.login(" ", "x"));
        assertThrows(ValidationException.class, () -> auth.login("budi", null));
        assertThrows(ValidationException.class, () -> auth.login("budi", ""));
    }

    @Test
    void loginMenolakUserTakAdaDanPasswordSalah() throws DomainException {
        auth.register("budi", "password123", "Budi");

        ValidationException tidakAda = assertThrows(ValidationException.class,
                () -> auth.login("tidak-ada", "password123"));
        ValidationException salah = assertThrows(ValidationException.class,
                () -> auth.login("budi", "salah-salah"));

        assertEquals("Username atau password salah", tidakAda.getMessage());
        assertEquals("Username atau password salah", salah.getMessage());
    }

    @Test
    void loginBerhasilMengembalikanUser() throws DomainException {
        User dibuat = auth.register("budi", "password123", "Budi");
        User masuk = auth.login(" budi ", "password123");
        assertEquals(dibuat.getId(), masuk.getId());
    }

    @Test
    void ensureRootAdminMembuatAdminLaluMenyelaraskanPassword() throws DomainException {
        auth.ensureRootAdmin("admin", "awal-12345");
        User admin = repo.findByUsername("admin").orElseThrow();
        assertEquals(Role.ADMIN, admin.getRole());
        assertEquals("Administrator", admin.getFullName());
        assertEquals(admin.getId(), auth.login("admin", "awal-12345").getId());

        auth.ensureRootAdmin("admin", "baru-67890");
        assertEquals(1, repo.findAll().size());
        assertEquals(admin.getId(), auth.login("admin", "baru-67890").getId());
        assertThrows(ValidationException.class, () -> auth.login("admin", "awal-12345"));
    }
}
