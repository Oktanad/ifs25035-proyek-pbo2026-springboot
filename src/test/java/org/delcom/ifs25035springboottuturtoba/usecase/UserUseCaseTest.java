package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserUseCaseTest {

    private final FakeUserRepository repo = new FakeUserRepository();
    private final UserUseCase useCase = new UserUseCase(repo);
    private int id;

    @BeforeEach
    void siapkan() {
        id = repo.save("budi", PasswordHasher.hash("lama-12345"), "Budi", Role.USER).getId();
    }

    @Test
    void listDanGet() throws EntityNotFoundException {
        assertEquals(1, useCase.list().size());
        assertEquals("budi", useCase.get(id).getUsername());
        assertThrows(EntityNotFoundException.class, () -> useCase.get(999));
    }

    @Test
    void updateProfileMenolakNamaKosong() {
        assertThrows(ValidationException.class, () -> useCase.updateProfile(id, null, null));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(id, "  ", null));
    }

    @Test
    void updateProfileTanpaPasswordBaruMempertahankanHash() throws DomainException {
        String hashLama = repo.findById(id).getPasswordHash();

        useCase.updateProfile(id, " Budi Baru ", null);
        assertEquals("Budi Baru", repo.findById(id).getFullName());
        assertEquals(hashLama, repo.findById(id).getPasswordHash());

        useCase.updateProfile(id, "Budi Baru", "   ");
        assertEquals(hashLama, repo.findById(id).getPasswordHash());
    }

    @Test
    void updateProfileMenolakPasswordPendek() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> useCase.updateProfile(id, "Budi", "pendek"));
        assertEquals("Password minimal 8 karakter", e.getMessage());
    }

    @Test
    void updateProfileDenganPasswordBaruMenggantiHash() throws DomainException {
        useCase.updateProfile(id, "Budi", "password-baru");
        User user = repo.findById(id);
        assertTrue(PasswordHasher.verify("password-baru", user.getPasswordHash()));
    }

    @Test
    void updateProfileUntukUserTakAdaGagal() {
        assertThrows(EntityNotFoundException.class, () -> useCase.updateProfile(999, "Budi", null));
    }

    @Test
    void updatePhotoMenyimpanPath() throws DomainException {
        useCase.updatePhoto(id, "/uploads/a.png");
        assertEquals("/uploads/a.png", repo.findById(id).getPhotoPath());
        assertThrows(EntityNotFoundException.class, () -> useCase.updatePhoto(999, "/uploads/b.png"));
    }
}
