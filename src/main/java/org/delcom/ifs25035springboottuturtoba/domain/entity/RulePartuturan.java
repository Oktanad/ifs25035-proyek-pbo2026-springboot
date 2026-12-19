package org.delcom.ifs25035springboottuturtoba.domain.entity;

/** Satu aturan penentuan panggilan. A adalah penutur, B lawan bicara; prioritas kecil dicoba lebih dulu. */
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