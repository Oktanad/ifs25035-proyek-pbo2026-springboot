package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Locale;

/** Satu rumpun besar leluhur (Master_Rumpun_Batak_Toba_Lengkap.csv). */
public record Rumpun(
        String idRumpun,
        String nama,
        String golonganUtama,
        String leluhurPangkal,
        String jalurSilsilah,
        String margaIndukUtama,
        String keteranganAdat) {

    /**
     * True bila teks menunjuk rumpun ini. Cocok dengan nama persis atau dengan teks yang
     * memuat nama itu dalam kurung: "Guru Tatea Bulan (Naimarata)" cocok dengan rumpun "Naimarata".
     */
    public boolean cocok(String teks) {
        if (teks == null || teks.isBlank()) {
            return false;
        }
        String t = teks.trim();
        return nama.equalsIgnoreCase(t)
                || t.toLowerCase(Locale.ROOT).endsWith("(" + nama.toLowerCase(Locale.ROOT) + ")");
    }
}