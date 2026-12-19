package org.delcom.ifs25035springboottuturtoba.domain;

import java.util.Locale;

/** Fungsi bantu teks untuk nama marga, rumpun, dan pencarian. */
public final class NamaMarga {

    private NamaMarga() {
    }

    /** "Rambe (Borbor)" menjadi "Rambe". */
    public static String dasar(String nama) {
        int buka = nama.indexOf('(');
        return buka > 0 ? nama.substring(0, buka).trim() : nama.trim();
    }

    public static boolean kosong(String teks) {
        return teks == null || teks.isBlank();
    }

    /** Sama persis tanpa memperhatikan huruf besar/kecil dan spasi tepi; null tidak pernah sama. */
    public static boolean sama(String a, String b) {
        return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
    }

    public static boolean mengandung(String teks, String kata) {
        return teks.toLowerCase(Locale.ROOT).contains(kata.trim().toLowerCase(Locale.ROOT));
    }
}