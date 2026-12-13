package org.delcom.ifs25035springboottuturtoba.domain.entity;

/** Satu pesan dalam percakapan dengan AI. peran = "system", "user", atau "assistant". */
public record PesanChat(String peran, String isi) {

    public static PesanChat sistem(String isi) {
        return new PesanChat("system", isi);
    }

    public static PesanChat pengguna(String isi) {
        return new PesanChat("user", isi);
    }

    public static PesanChat asisten(String isi) {
        return new PesanChat("assistant", isi);
    }

    public boolean dariPengguna() {
        return "user".equals(peran);
    }
}