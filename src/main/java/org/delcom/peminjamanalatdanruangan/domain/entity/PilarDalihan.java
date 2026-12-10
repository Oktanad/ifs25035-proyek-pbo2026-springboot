package org.delcom.peminjamanalatdanruangan.domain.entity;

import java.util.Locale;

public enum PilarDalihan {
    HULA_HULA("Hula-hula"),
    DONGAN_TUBU("Dongan Tubu"),
    BORU("Boru"),
    LINTAS_GENERASI("Lintas generasi"),
    SESUAI_JALUR("Sesuai jalur hubungan");

    private final String label;

    PilarDalihan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Menerjemahkan teks dari CSV, misalnya "Dongan Tubu / umum" atau "Hula-hula / Boru sesuai jalur". */
    public static PilarDalihan dariTeks(String teks) {
        if (teks == null || teks.isBlank()) {
            return SESUAI_JALUR;
        }
        String t = teks.trim().toLowerCase(Locale.ROOT);
        if (t.startsWith("lintas")) {
            return LINTAS_GENERASI;
        }
        if (t.startsWith("dongan")) {
            return DONGAN_TUBU;
        }
        if (t.contains("/")) {
            return SESUAI_JALUR;
        }
        if (t.startsWith("hula")) {
            return HULA_HULA;
        }
        if (t.startsWith("boru")) {
            return BORU;
        }
        return SESUAI_JALUR;
    }
}