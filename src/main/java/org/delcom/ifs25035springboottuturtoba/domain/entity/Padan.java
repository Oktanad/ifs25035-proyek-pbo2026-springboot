package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Locale;

/** Satu ikatan padan antara dua marga (Data_Padan_Marga_Batak_Toba_Lengkap-v2.csv). */
public record Padan(
        String idPadan,
        String margaA,
        String margaB,
        String cakupan,
        String mencakupSeluruh,
        String keterangan) {

    /** True bila padan ini mengikat seluruh keturunan; false bila hanya cabang tertentu. */
    public boolean seluruhKeturunan() {
        return mencakupSeluruh != null && mencakupSeluruh.trim().toLowerCase(Locale.ROOT).startsWith("ya");
    }

    /** True bila marga ini adalah salah satu pihak padan (nama persis, huruf besar/kecil diabaikan). */
    public boolean melibatkan(String marga) {
        return marga != null
                && (margaA.equalsIgnoreCase(marga.trim()) || margaB.equalsIgnoreCase(marga.trim()));
    }

    /** Marga di seberang padan; null bila marga yang diberikan bukan pihak padan ini. */
    public String pasanganDari(String marga) {
        if (marga == null) {
            return null;
        }
        if (margaA.equalsIgnoreCase(marga.trim())) {
            return margaB;
        }
        if (margaB.equalsIgnoreCase(marga.trim())) {
            return margaA;
        }
        return null;
    }

    /**
     * True bila padan ini menyangkut marga dengan nama tersebut. Sisi padan boleh berupa nama lengkap,
     * nama tanpa kurung, atau cabang: sisi "Sitorus Pane" menyangkut marga Sitorus, dan sebaliknya.
     */
    public boolean menyangkut(String namaMarga) {
        return sisiCocok(margaA, namaMarga) || sisiCocok(margaB, namaMarga);
    }

    /** Sisi di seberang padan terhadap marga ini (sisi A bila marga ini cocok dengan sisi B). */
    public String pihakLain(String namaMarga) {
        return sisiCocok(margaA, namaMarga) ? margaB : margaA;
    }

    private static boolean sisiCocok(String sisi, String nama) {
        if (sisi == null || nama == null || nama.isBlank()) {
            return false;
        }
        String s = sisi.trim().toLowerCase(Locale.ROOT);
        String n = nama.trim().toLowerCase(Locale.ROOT);
        String sd = dasar(s);
        String nd = dasar(n);
        return s.equals(n) || sd.equals(nd) || sd.startsWith(nd + " ") || nd.startsWith(sd + " ");
    }

    private static String dasar(String teks) {
        int buka = teks.indexOf('(');
        return buka > 0 ? teks.substring(0, buka).trim() : teks;
    }
}