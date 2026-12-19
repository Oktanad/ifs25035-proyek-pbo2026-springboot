package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Locale;
import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;

/** Satu ikatan padan antara dua marga. */
public record Padan(
        String idPadan,
        String margaA,
        String margaB,
        String cakupan,
        String mencakupSeluruh,
        String keterangan) {

    /** True bila padan mengikat seluruh keturunan; false bila hanya cabang tertentu. */
    public boolean seluruhKeturunan() {
        return mencakupSeluruh != null
                && mencakupSeluruh.trim().toLowerCase(Locale.ROOT).startsWith("ya");
    }

    /** Marga di seberang padan, bila marga yang diberikan adalah salah satu pihaknya (nama persis). */
    public Optional<String> pasanganDari(String marga) {
        if (NamaMarga.sama(margaA, marga)) {
            return Optional.of(margaB);
        }
        return NamaMarga.sama(margaB, marga) ? Optional.of(margaA) : Optional.empty();
    }

    public boolean melibatkan(String marga) {
        return pasanganDari(marga).isPresent();
    }

    /**
     * True bila padan menyangkut marga ini. Sisi padan boleh nama lengkap, nama tanpa kurung,
     * atau cabang: sisi "Sitorus Pane" menyangkut marga Sitorus, dan sebaliknya.
     */
    public boolean menyangkut(String namaMarga) {
        return sisiCocok(margaA, namaMarga) || sisiCocok(margaB, namaMarga);
    }

    /** Sisi di seberang padan terhadap marga ini. */
    public String pihakLain(String namaMarga) {
        return sisiCocok(margaA, namaMarga) ? margaB : margaA;
    }

    private static boolean sisiCocok(String sisi, String nama) {
        if (NamaMarga.kosong(nama)) {
            return false;
        }
        String s = sisi.trim().toLowerCase(Locale.ROOT);
        String n = nama.trim().toLowerCase(Locale.ROOT);
        String sd = NamaMarga.dasar(s);
        String nd = NamaMarga.dasar(n);
        return s.equals(n) || sd.equals(nd) || sd.startsWith(nd + " ") || nd.startsWith(sd + " ");
    }
}