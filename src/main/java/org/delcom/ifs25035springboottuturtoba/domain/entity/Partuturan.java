package org.delcom.ifs25035springboottuturtoba.domain.entity;

/** Satu istilah panggilan (master_partuturan.csv). genderTarget berisi "L", "P", atau "L/P". */
public record Partuturan(
        String idTutur,
        String namaPanggilan,
        String kategoriDalihan,
        String genderTarget,
        String tingkatGenerasi,
        String penjelasan) {
}