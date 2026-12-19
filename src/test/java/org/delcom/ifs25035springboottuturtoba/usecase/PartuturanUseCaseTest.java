package org.delcom.ifs25035springboottuturtoba.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

class PartuturanUseCaseTest {

    private static Partuturan istilah(String id, String nama, String kategori, String gender) {
        return new Partuturan(id, nama, kategori, gender, "Generasi 0", "Penjelasan " + nama);
    }

    private static RulePartuturan aturan(String id, int prioritas, String kondisi,
                                         JenisKelamin a, JenisKelamin b, RelasiUsia usia) {
        return new RulePartuturan(id, prioritas, kondisi, "Deskripsi " + kondisi, a, b, usia,
                "Panggil " + id, "Dipanggil " + id, "Hula-hula", null);
    }

    private final PartuturanUseCase useCase = new PartuturanUseCase(
            new RepoPalsu.Istilah(new ArrayList<>(List.of(
                    istilah("T1", "Tulang", "Hula-hula", "L"),
                    istilah("T2", "Namboru", "Boru", "P"),
                    istilah("T3", "Lae", "Dongan Tubu", "L/P"),
                    istilah("T4", "Pariban", "Hula-hula", null)))),
            new RepoPalsu.Aturan(new ArrayList<>(List.of(
                    aturan("R3", 3, "UMUM", JenisKelamin.LAKI_LAKI, JenisKelamin.LAKI_LAKI, RelasiUsia.ANY),
                    aturan("R1", 1, "MARPADAN", JenisKelamin.LAKI_LAKI, JenisKelamin.LAKI_LAKI,
                            RelasiUsia.SEBAYA),
                    aturan("R2", 2, "UMUM", JenisKelamin.LAKI_LAKI, JenisKelamin.PEREMPUAN, RelasiUsia.ANY)))));

    @Test
    void kamusTanpaSaringanMengembalikanSemua() {
        assertEquals(4, useCase.kamus("", null, null).size());
    }

    @Test
    void kamusMencariNamaTanpaMemperhatikanHurufBesar() {
        assertEquals(1, useCase.kamus("tulang", null, null).size());
    }

    @Test
    void kamusMenyaringKategoriSebagian() {
        assertEquals(2, useCase.kamus("", "Hula", null).size());
        assertEquals(4, useCase.kamus("", "  ", null).size());
    }

    @Test
    void kamusMenyaringJenisKelamin() {
        List<Partuturan> lakiLaki = useCase.kamus("", null, JenisKelamin.LAKI_LAKI);
        List<Partuturan> perempuan = useCase.kamus("", null, JenisKelamin.PEREMPUAN);

        assertEquals(3, lakiLaki.size());
        assertEquals(3, perempuan.size());
        assertEquals("Namboru", perempuan.get(0).namaPanggilan());
    }

    @Test
    void daftarKondisiUrutPrioritasTanpaKembar() {
        assertEquals(List.of("MARPADAN", "UMUM"), useCase.daftarKondisi());
    }

    @Test
    void tentukanMenolakBilaJenisKelaminBelumDipilih() {
        assertThrows(ValidationException.class,
                () -> useCase.tentukan(null, JenisKelamin.LAKI_LAKI, null, null));
        assertThrows(ValidationException.class,
                () -> useCase.tentukan(JenisKelamin.LAKI_LAKI, null, null, null));
    }

    @Test
    void tentukanMengurutkanDariPrioritasTerkecil() throws Exception {
        List<RulePartuturan> hasil = useCase.tentukan(
                JenisKelamin.LAKI_LAKI, JenisKelamin.LAKI_LAKI, null, null);

        assertEquals(List.of("R1", "R3"), hasil.stream().map(RulePartuturan::idRule).toList());
    }

    @Test
    void tentukanMenyaringKondisi() throws Exception {
        List<RulePartuturan> hasil = useCase.tentukan(
                JenisKelamin.LAKI_LAKI, JenisKelamin.LAKI_LAKI, "umum", null);

        assertEquals(1, hasil.size());
        assertEquals("R3", hasil.get(0).idRule());
    }

    @Test
    void tentukanMenyaringUsiaTapiMenerimaAturanBerapaPun() throws Exception {
        List<RulePartuturan> sebaya = useCase.tentukan(
                JenisKelamin.LAKI_LAKI, JenisKelamin.LAKI_LAKI, null, RelasiUsia.SEBAYA);
        List<RulePartuturan> lebihMuda = useCase.tentukan(
                JenisKelamin.LAKI_LAKI, JenisKelamin.LAKI_LAKI, null, RelasiUsia.LEBIH_MUDA);

        assertEquals(2, sebaya.size());
        assertEquals(1, lebihMuda.size());
        assertEquals("R3", lebihMuda.get(0).idRule());
    }

    @Test
    void tentukanKombinasiTanpaAturanMengembalikanKosong() throws Exception {
        assertEquals(0, useCase.tentukan(
                JenisKelamin.PEREMPUAN, JenisKelamin.PEREMPUAN, null, null).size());
    }
}