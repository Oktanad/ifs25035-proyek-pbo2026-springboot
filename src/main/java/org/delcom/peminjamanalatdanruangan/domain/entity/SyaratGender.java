package org.delcom.peminjamanalatdanruangan.domain.entity;

import java.util.Locale;

public enum SyaratGender {
    LAKI_LAKI("Laki-laki"),
    PEREMPUAN("Perempuan"),
    SEMUA("Laki-laki atau perempuan"),
    LAWAN_JENIS("Lawan jenis");

    private final String label;

    SyaratGender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Apakah penutur (yang bertanya) memenuhi syarat ini. */
    public boolean cocokUntukPenutur(JenisKelamin penutur) {
        return switch (this) {
            case LAKI_LAKI -> penutur == JenisKelamin.LAKI_LAKI;
            case PEREMPUAN -> penutur == JenisKelamin.PEREMPUAN;
            case SEMUA, LAWAN_JENIS -> true;
        };
    }

    /** Apakah lawan bicara memenuhi syarat ini, dilihat dari jenis kelamin penutur. */
    public boolean cocokUntukLawanBicara(JenisKelamin penutur, JenisKelamin lawan) {
        return switch (this) {
            case LAKI_LAKI -> lawan == JenisKelamin.LAKI_LAKI;
            case PEREMPUAN -> lawan == JenisKelamin.PEREMPUAN;
            case SEMUA -> true;
            case LAWAN_JENIS -> penutur != lawan;
        };
    }

    public static SyaratGender dariTeks(String teks) {
        if (teks == null || teks.isBlank()) {
            return SEMUA;
        }
        String t = teks.trim().toLowerCase(Locale.ROOT);
        if (t.contains("lawan jenis")) {
            return LAWAN_JENIS;
        }
        boolean laki = t.contains("laki");
        boolean perempuan = t.contains("perempuan");
        if (laki && perempuan) {
            return SEMUA;
        }
        if (laki) {
            return LAKI_LAKI;
        }
        if (perempuan) {
            return PEREMPUAN;
        }
        return SEMUA;
    }
}