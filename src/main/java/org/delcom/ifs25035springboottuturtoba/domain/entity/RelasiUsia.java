package org.delcom.ifs25035springboottuturtoba.domain.entity;

/** Posisi B terhadap A, sesuai kolom relasi_usia_b_thd_a pada data aturan. */
public enum RelasiUsia {
    BEDA_1_GENERASI_ATAS,
    BEDA_1_GENERASI_BAWAH,
    LEBIH_TUA,
    SEBAYA,
    LEBIH_MUDA,
    ANY
}