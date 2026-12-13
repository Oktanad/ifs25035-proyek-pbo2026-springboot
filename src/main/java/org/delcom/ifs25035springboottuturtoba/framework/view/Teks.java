package org.delcom.ifs25035springboottuturtoba.framework.view;

/** Semua teks bahasa Batak di satu tempat. Mengoreksi satu kata cukup di file ini. */
public final class Teks {

    private Teks() {
    }

    public static final String NAMA_APLIKASI = "TuturToba AI";

    // Banner beranda
    public static final String SALAM_PEMBUKA = "Horas, Dongan!";
    public static final String SAPAAN_HERO =
            "Biar nggak canggung pas ketemu halak hita, yuk cek panggilan adatmu di sini.";
    public static final String PRINSIP_HERO =
            "Hormat ke hula-hula, akrab sama dongan tubu, sayang ke boru.";

    // Menu
    public static final String MENU_BERANDA = "Jabu";
    public static final String MENU_PARTUTURAN = "Partuturan";
    public static final String MENU_TANYA_AI = "Manungkun AI";   // PERLU DICEK: manungkun = bertanya
    public static final String MENU_ADAT = "Adat";
    public static final String MENU_TAROMBO = "Tarombo";
    public static final String MENU_PADAN = "Padan";
    public static final String MENU_MARGA = "Marga";
    public static final String GRUP_PELENGKAP = "Pelengkap";
    public static final String GRUP_AKUN = "Akun";

    // Judul bagian di beranda
    public static final String JUDUL_ASAL = "Bona ni pinasa";    // PERLU DICEK: tanah/kampung asal
    public static final String ARTI_ASAL = "Asal muasal";
    public static final String JUDUL_CARI = "Mangalului partuturan"; // PERLU DICEK: mencari
    public static final String ARTI_CARI = "Cari partuturan";

    // Ungkapan
    public static final String PERMISI = "Santabi";
    public static final String TERIMA_KASIH = "Mauliate";
    public static final String PENUTUP = "Horas jala gabe";

    /** Judul halaman sementara, berdasarkan alamat (segmen pertama URL). */
    public static String judulHalaman(String segmen) {
        if (segmen == null) {
            return NAMA_APLIKASI;
        }
        return switch (segmen) {
            case "partuturan" -> MENU_PARTUTURAN;
            case "manungkun" -> MENU_TANYA_AI;
            case "adat" -> MENU_ADAT;
            case "tarombo" -> MENU_TAROMBO;
            case "padan" -> MENU_PADAN;
            case "marga" -> MENU_MARGA;
            default -> NAMA_APLIKASI;
        };
    }
}