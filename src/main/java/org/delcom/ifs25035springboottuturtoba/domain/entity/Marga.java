package org.delcom.ifs25035springboottuturtoba.domain.entity;

/**
 * Satu marga beserta sub-marga/cabangnya (Daftar_Marga_Batak_Toba_dan_Sub_Marga.csv).
 * subMargaCabang berisi daftar cabang dipisah koma, atau null bila tidak ada.
 */
public record Marga(
        String idMarga,
        String nama,
        String rumpunUtama,
        String margaInduk,
        String subMargaCabang,
        String jalurSilsilah) {

    /** Nama tanpa keterangan kurung: "Rambe (Borbor)" menjadi "Rambe". */
    public String namaDasar() {
        int buka = nama.indexOf('(');
        return buka > 0 ? nama.substring(0, buka).trim() : nama;
    }

    /** True bila teks sama dengan nama lengkap atau nama dasar marga ini (huruf besar/kecil diabaikan). */
    public boolean punyaNama(String teks) {
        if (teks == null || teks.isBlank()) {
            return false;
        }
        String t = teks.trim();
        return nama.equalsIgnoreCase(t) || namaDasar().equalsIgnoreCase(t);
    }

    /** Daftar cabang sebagai list; kosong bila tidak ada. */
    public java.util.List<String> daftarCabang() {
        if (subMargaCabang == null) {
            return java.util.List.of();
        }
        return java.util.Arrays.stream(subMargaCabang.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}