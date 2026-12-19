package org.delcom.ifs25035springboottuturtoba.domain.entity;

/** Pengguna aplikasi. Tidak dapat diubah; perubahan membuat salinan baru. */
public record User(
        int id,
        String username,
        String passwordHash,
        String fullName,
        Role role,
        String photoPath) {

    public User denganProfil(String namaBaru, String hashBaru) {
        return new User(id, username, hashBaru, namaBaru, role, photoPath);
    }

    public User denganFoto(String fotoBaru) {
        return new User(id, username, passwordHash, fullName, role, fotoBaru);
    }

    /** Hash kata sandi sengaja tidak ikut dicetak. */
    @Override
    public String toString() {
        return "User[id=" + id + ", username=" + username + ", role=" + role + "]";
    }
}