package org.delcom.ifs25035springboottuturtoba.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class UserUseCaseTest {

    private final RepoPalsu.Pengguna users = new RepoPalsu.Pengguna();
    private final UserUseCase useCase = new UserUseCase(users);

    private User buatPengguna() {
        return users.save("nadya", PasswordHasher.hash("sandilama1"), "Nadya", Role.USER);
    }

    @Test
    void listDanGetMengembalikanPengguna() throws Exception {
        User user = buatPengguna();

        assertEquals(1, useCase.list().size());
        assertEquals("nadya", useCase.get(user.id()).username());
    }

    @Test
    void getPenggunaTidakAdaMelempar() {
        assertThrows(EntityNotFoundException.class, () -> useCase.get(99));
    }

    @Test
    void updateProfileTanpaSandiBaruMempertahankanSandiLama() throws Exception {
        User user = buatPengguna();

        useCase.updateProfile(user.id(), "  Nadya Baru ", "  ");

        User sesudah = useCase.get(user.id());
        assertEquals("Nadya Baru", sesudah.fullName());
        assertEquals(user.passwordHash(), sesudah.passwordHash());
    }

    @Test
    void updateProfileDenganSandiBaruMengenkripsiLagi() throws Exception {
        User user = buatPengguna();

        useCase.updateProfile(user.id(), "Nadya", "sandibaru99");

        assertTrue(PasswordHasher.verify("sandibaru99", useCase.get(user.id()).passwordHash()));
    }

    @Test
    void updateProfileMenolakNamaKosongDanSandiPendek() {
        User user = buatPengguna();

        assertThrows(ValidationException.class, () -> useCase.updateProfile(user.id(), " ", null));
        assertThrows(ValidationException.class, () -> useCase.updateProfile(user.id(), "Nadya", "pendek"));
    }

    @Test
    void updatePhotoMenyimpanJalurFoto() throws Exception {
        User user = buatPengguna();
        assertNull(user.photoPath());

        useCase.updatePhoto(user.id(), "foto/nadya.png");

        assertEquals("foto/nadya.png", useCase.get(user.id()).photoPath());
    }
}