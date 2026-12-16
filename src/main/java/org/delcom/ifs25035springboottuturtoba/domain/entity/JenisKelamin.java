package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Locale;

public enum JenisKelamin {
    LAKI_LAKI("Laki-laki"),
    PEREMPUAN("Perempuan");

    private final String label;

    JenisKelamin(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** "L" menjadi LAKI_LAKI, "P" menjadi PEREMPUAN (huruf besar/kecil tidak berpengaruh). */
    public static JenisKelamin dariKode(String kode) {
        if (kode != null) {
            String k = kode.trim().toUpperCase(Locale.ROOT);
            if (k.equals("L")) {
                return LAKI_LAKI;
            }
            if (k.equals("P")) {
                return PEREMPUAN;
            }
        }
        throw new IllegalArgumentException("Kode jenis kelamin harus L atau P, bukan: " + kode);
    }
}