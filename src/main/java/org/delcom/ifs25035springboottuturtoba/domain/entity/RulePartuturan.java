package org.delcom.ifs25035springboottuturtoba.domain.entity;

/**
 * Satu aturan penentuan panggilan (master_partuturan.csv). A adalah penutur, B lawan bicara.
 * Prioritas lebih kecil dicoba lebih dulu.
 */
public record RulePartuturan(
        String idRule,
        int prioritas,
        String kodeKondisi,
        String deskripsiKondisi,
        JenisKelamin genderA,
        JenisKelamin genderB,
        RelasiUsia relasiUsia,
        String panggilanAKeB,
        String panggilanBKeA,
        String kategoriDalihanB,
        String catatanLogika) {
}