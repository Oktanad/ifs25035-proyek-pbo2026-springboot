package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Locale;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;

/** Satu rumpun besar leluhur. */
public record Rumpun(
        String idRumpun,
        String nama,
        String golonganUtama,
        String leluhurPangkal,
        String jalurSilsilah,
        String margaIndukUtama,
        String keteranganAdat) {

    /**
     * True bila teks menunjuk rumpun ini: nama persis, atau teks yang berakhir dengan nama itu
     * dalam kurung ("Guru Tatea Bulan (Naimarata)" cocok dengan rumpun "Naimarata").
     */
    public boolean cocok(String teks) {
        if (NamaMarga.kosong(teks)) {
            return false;
        }
        return NamaMarga.sama(nama, teks)
                || teks.trim().toLowerCase(Locale.ROOT).endsWith("(" + nama.toLowerCase(Locale.ROOT) + ")");
    }
}