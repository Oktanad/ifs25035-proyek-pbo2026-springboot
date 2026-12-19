package org.delcom.ifs25035springboottuturtoba.domain.entity;

import java.util.Arrays;
import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;

/** Satu marga beserta cabangnya. subMargaCabang berisi daftar dipisah koma, atau null. */
public record Marga(
        String idMarga,
        String nama,
        String rumpunUtama,
        String margaInduk,
        String subMargaCabang,
        String jalurSilsilah) {

    public String namaDasar() {
        return NamaMarga.dasar(nama);
    }

    /** True bila teks sama dengan nama lengkap atau nama dasar marga ini. */
    public boolean punyaNama(String teks) {
        if (NamaMarga.kosong(teks)) {
            return false;
        }
        return NamaMarga.sama(nama, teks) || NamaMarga.sama(namaDasar(), teks);
    }

    public List<String> daftarCabang() {
        if (subMargaCabang == null) {
            return List.of();
        }
        return Arrays.stream(subMargaCabang.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}