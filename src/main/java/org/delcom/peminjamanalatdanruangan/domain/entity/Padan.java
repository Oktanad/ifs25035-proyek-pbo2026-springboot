package org.delcom.peminjamanalatdanruangan.domain.entity;

/** Satu ikatan padan antara dua marga (aturan_padan.csv). */
public record Padan(
        String idPadan,
        String margaA,
        String margaB,
        String cakupan,
        String keterangan) {

    /** True bila marga ini adalah salah satu pihak padan. */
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
}