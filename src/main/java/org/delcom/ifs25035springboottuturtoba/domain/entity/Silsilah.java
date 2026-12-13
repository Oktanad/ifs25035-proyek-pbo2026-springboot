package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Arrays;
import java.util.List;

/** Satu baris silsilah (Silsilah_Marga_Batak_Toba_Lengkap.csv); dipakai halaman Tarombo dan catatan marga. */
public record Silsilah(
        String idSilsilah,
        String nama,
        String rumpunUtama,
        String margaInduk,
        int generasiKe,
        String jalurSilsilah) {

    /** Nama tanpa keterangan kurung: "Rambe (Borbor)" menjadi "Rambe". */
    public String namaDasar() {
        int buka = nama.indexOf('(');
        return buka > 0 ? nama.substring(0, buka).trim() : nama;
    }

    /** Jalur dipecah menjadi urutan leluhur, dari Si Raja Batak sampai marga ini. */
    public List<String> langkahJalur() {
        return Arrays.stream(jalurSilsilah.split("→")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}