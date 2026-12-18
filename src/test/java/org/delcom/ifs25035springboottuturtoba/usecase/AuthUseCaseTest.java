package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthUseCaseTest {

    private IUserRepository users;
    private AuthUseCase auth;

    @BeforeEach
    void setUp() {
        users = mock(IUserRepository.class);
        auth = new AuthUseCase(users);
    }

    private static User user(String username, String password) {
        return new User(1, username, PasswordHasher.hash(password), "Nama", Role.USER, null);
    }

    @Test
    void registerMenolakUsernameKosong() {
        assertThrows(ValidationException.class, () -> auth.register(null, "password123", "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("   ", "password123", "Nama"));
    }

    @Test
    void registerMenolakPasswordPendek() {
        assertThrows(ValidationException.class, () -> auth.register("budi", null, "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("budi", "pendek", "Nama"));
    }

    @Test
    void registerMenolakNamaKosong() {
        assertThrows(ValidationException.class, () -> auth.register("budi", "password123", null));
        assertThrows(ValidationException.class, () -> auth.register("budi", "password123", " "));
    }

    @Test
    void registerMenolakUsernameYangSudahDipakai() {
        when(users.findByUsername("budi")).thenReturn(Optional.of(user("budi", "password123")));
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register(" budi ", "password123", "Budi"));
        assertTrue(e.getMessage().contains("sudah dipakai"));
        verify(users, never()).save(anyString(), anyString(), anyString(), any());
    }

    @Test
    void registerBerhasilMenyimpanSebagaiUser() throws Exception {
        User tersimpan = user("budi", "password123");
        when(users.findByUsername("budi")).thenReturn(Optional.empty());
        when(users.save(eq("budi"), anyString(), eq("Budi Santoso"), eq(Role.USER))).thenReturn(tersimpan);

        assertSame(tersimpan, auth.register(" budi ", "password123", " Budi Santoso "));
    }

    @Test
    void loginMenolakInputKosong() {
        assertThrows(ValidationException.class, () -> auth.login(null, "password123"));
        assertThrows(ValidationException.class, () -> auth.login("  ", "password123"));
        assertThrows(ValidationException.class, () -> auth.login("budi", null));
        assertThrows(ValidationException.class, () -> auth.login("budi", ""));
    }

    @Test
    void loginMenolakUserTidakAda() {
        when(users.findByUsername("budi")).thenReturn(Optional.empty());
        ValidationException e = assertThrows(ValidationException.class, () -> auth.login("budi", "password123"));
        assertEquals("Username atau password salah", e.getMessage());
    }

    @Test
    void loginMenolakPasswordSalah() {
        when(users.findByUsername("budi")).thenReturn(Optional.of(user("budi", "password123")));
        assertThrows(ValidationException.class, () -> auth.login("budi", "salahsalah"));
    }

    @Test
    void loginBerhasil() throws Exception {
        User budi = user("budi", "password123");
        when(users.findByUsername("budi")).thenReturn(Optional.of(budi));
        assertSame(budi, auth.login(" budi ", "password123"));
    }

    @Test
    void ensureRootAdminMembuatAdminBilaBelumAda() throws Exception {
        when(users.findByUsername("admin")).thenReturn(Optional.empty());
        auth.ensureRootAdmin("admin", "rahasia123");
        verify(users).save(eq("admin"), anyString(), eq("Administrator"), eq(Role.ADMIN));
    }

    @Test
    void ensureRootAdminMenyelaraskanPasswordBilaSudahAda() throws Exception {
        User admin = new User(7, "admin", "lama", "Administrator", Role.ADMIN, null);
        when(users.findByUsername("admin")).thenReturn(Optional.of(admin));
        auth.ensureRootAdmin("admin", "rahasia123");
        verify(users).updateProfile(eq(7), eq("Administrator"), anyString());
        verify(users, never()).save(anyString(), anyString(), anyString(), any());
    }
}
