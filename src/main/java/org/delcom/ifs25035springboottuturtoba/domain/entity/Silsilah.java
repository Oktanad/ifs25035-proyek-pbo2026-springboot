package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Arrays;
import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;

/** Satu baris silsilah untuk halaman Tarombo dan catatan marga. */
public record Silsilah(
        String idSilsilah,
        String nama,
        String rumpunUtama,
        String margaInduk,
        int generasiKe,
        String jalurSilsilah) {

    public String namaDasar() {
        return NamaMarga.dasar(nama);
    }

    /** Jalur dipecah menjadi urutan leluhur, dari Si Raja Batak sampai marga ini. */
    public List<String> langkahJalur() {
        return Arrays.stream(jalurSilsilah.split("→"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}