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

    /** "L" menjadi LAKI_LAKI dan "P" menjadi PEREMPUAN; huruf besar/kecil tidak berpengaruh. */
    public static JenisKelamin dariKode(String kode) {
        String k = kode == null ? "" : kode.trim().toUpperCase(Locale.ROOT);
        return switch (k) {
            case "L" -> LAKI_LAKI;
            case "P" -> PEREMPUAN;
            default -> throw new IllegalArgumentException("Kode jenis kelamin harus L atau P, bukan: " + kode);
        };
    }
}