package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;

/** Pendaftaran dan masuk. Aturan isian dan kata sandi ada di sini, bukan di halaman. */
public class AuthUseCase {

    static final int SANDI_MINIMAL = 8;

    private final IUserRepository users;

    public AuthUseCase(IUserRepository users) {
        this.users = users;
    }

    public User register(String username, String password, String fullName) throws ValidationException {
        if (kosong(username)) {
            throw new ValidationException("Username tidak boleh kosong");
        }
        if (password == null || password.length() < SANDI_MINIMAL) {
            throw new ValidationException("Password minimal " + SANDI_MINIMAL + " karakter");
        }
        if (kosong(fullName)) {
            throw new ValidationException("Nama lengkap tidak boleh kosong");
        }
        String nama = username.trim();
        if (users.findByUsername(nama).isPresent()) {
            throw new ValidationException("Username sudah dipakai");
        }
        return users.save(nama, PasswordHasher.hash(password), fullName.trim(), Role.USER);
    }

    public User login(String username, String password) throws ValidationException {
        if (kosong(username) || password == null || password.isEmpty()) {
            throw new ValidationException("Username dan password wajib diisi");
        }
        return users.findByUsername(username.trim())
                .filter(u -> PasswordHasher.verify(password, u.passwordHash()))
                .orElseThrow(() -> new ValidationException("Username atau password salah"));
    }

    private static boolean kosong(String teks) {
        return teks == null || teks.isBlank();
    }
}