package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserUseCaseTest {

    private IUserRepository users;
    private UserUseCase useCase;
    private User budi;

    @BeforeEach
    void setUp() throws Exception {
        users = mock(IUserRepository.class);
        useCase = new UserUseCase(users);
        budi = new User(3, "budi", "hash-lama", "Budi", Role.USER, null);
        when(users.findById(3)).thenReturn(budi);
    }

    @Test
    void listDanGetMeneruskanKeRepository() throws Exception {
        when(users.findAll()).thenReturn(List.of(budi));
        assertEquals(List.of(budi), useCase.list());
        assertSame(budi, useCase.get(3));
    }

    @Test
    void updateProfileMenolakNamaKosong() {
        assertThrows(ValidationException.class, () -> useCase.updateProfile(3, null, "password123"));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(3, "  ", "password123"));
    }

    @Test
    void updateProfileMenolakPasswordBaruPendek() throws Exception {
        ValidationException e = assertThrows(ValidationException.class,
                () -> useCase.updateProfile(3, "Budi Baru", "pendek"));
        assertTrue(e.getMessage().contains("8 karakter"));
        verify(users, never()).updateProfile(anyInt(), anyString(), anyString());
    }

    @Test
    void updateProfileTanpaPasswordBaruMempertahankanHashLama() throws Exception {
        useCase.updateProfile(3, " Budi Baru ", null);
        useCase.updateProfile(3, "Budi Baru", "   ");
        verify(users, times(2)).updateProfile(3, "Budi Baru", "hash-lama");
    }

    @Test
    void updateProfileDenganPasswordBaruMenyimpanHashBaru() throws Exception {
        useCase.updateProfile(3, "Budi Baru", "passwordbaru");
        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(users).updateProfile(org.mockito.ArgumentMatchers.eq(3),
                org.mockito.ArgumentMatchers.eq("Budi Baru"), hash.capture());
        assertTrue(PasswordHasher.verify("passwordbaru", hash.getValue()));
    }

    @Test
    void updatePhotoMeneruskanKeRepository() throws Exception {
        useCase.updatePhoto(3, "uploads/budi.png");
        verify(users).updatePhoto(3, "uploads/budi.png");
    }
}