package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PartuturanUseCaseTest {

    private static final class PartuturanRepo implements IPartuturanRepository {
        private final List<Partuturan> data = new ArrayList<>();

        PartuturanRepo(List<Partuturan> awal) {
            data.addAll(awal);
        }

        @Override
        public Partuturan save(Partuturan p) {
            data.add(p);
            return p;
        }

        @Override
        public List<Partuturan> findAll() {
            return data;
        }

        @Override
        public Partuturan findById(String id) throws EntityNotFoundException {
            return data.stream().filter(p -> p.idTutur().equals(id)).findFirst()
                    .orElseThrow(() -> new EntityNotFoundException(id));
        }

        @Override
        public Partuturan update(Partuturan p) {
            return p;
        }

        @Override
        public void delete(String id) {
            data.removeIf(p -> p.idTutur().equals(id));
        }
    }

    private static final class RuleRepo implements IRulePartuturanRepository {
        private final List<RulePartuturan> data = new ArrayList<>();

        RuleRepo(List<RulePartuturan> awal) {
            data.addAll(awal);
        }

        @Override
        public RulePartuturan save(RulePartuturan r) {
            data.add(r);
            return r;
        }

        @Override
        public List<RulePartuturan> findAll() {
            return data;
        }

        @Override
        public RulePartuturan findById(String id) throws EntityNotFoundException {
            return data.stream().filter(r -> r.idRule().equals(id)).findFirst()
                    .orElseThrow(() -> new EntityNotFoundException(id));
        }

        @Override
        public RulePartuturan update(RulePartuturan r) {
            return r;
        }

        @Override
        public void delete(String id) {
            data.removeIf(r -> r.idRule().equals(id));
        }
    }

    private static RulePartuturan rule(String id, int prioritas, String kondisi, JenisKelamin a,
                                       JenisKelamin b, RelasiUsia usia) {
        return new RulePartuturan(id, prioritas, kondisi, null, a, b, usia, "x", "y", null, null);
    }

    private final PartuturanUseCase useCase = new PartuturanUseCase(
            new PartuturanRepo(List.of(
                    new Partuturan("t1", "Tulang", "Hula-hula", "L", null, null),
                    new Partuturan("t2", "Namboru", "Boru", "P", null, null),
                    new Partuturan("t3", "Amang", "Dongan Tubu", "L/P", null, null),
                    new Partuturan("t4", "Anonim", null, null, null, null))),
            new RuleRepo(List.of(
                    rule("r1", 2, "K2", JenisKelamin.LAKI_LAKI, JenisKelamin.PEREMPUAN, RelasiUsia.ANY),
                    rule("r2", 1, "K1", JenisKelamin.LAKI_LAKI, JenisKelamin.PEREMPUAN, RelasiUsia.LEBIH_TUA),
                    rule("r3", 3, "K1", JenisKelamin.LAKI_LAKI, JenisKelamin.PEREMPUAN, RelasiUsia.LEBIH_MUDA),
                    rule("r4", 4, "K3", JenisKelamin.PEREMPUAN, JenisKelamin.LAKI_LAKI, RelasiUsia.SEBAYA))));

    private static List<String> namaPanggilan(List<Partuturan> daftar) {
        return daftar.stream().map(Partuturan::namaPanggilan).toList();
    }

    private static List<String> idRule(List<RulePartuturan> daftar) {
        return daftar.stream().map(RulePartuturan::idRule).toList();
    }

    @Test
    void kamusTanpaSaringanMenampilkanSemua() {
        assertEquals(4, useCase.kamus(null, null, null).size());
        assertEquals(4, useCase.kamus("  ", "  ", null).size());
    }

    @Test
    void kamusMenyaringNamaDanKategori() {
        assertEquals(List.of("Tulang"), namaPanggilan(useCase.kamus("tulang", null, null)));
        assertEquals(List.of("Tulang"), namaPanggilan(useCase.kamus(null, "Hula", null)));
        assertEquals(List.of(), namaPanggilan(useCase.kamus(null, "Tidak ada", null)));
    }

    @Test
    void kamusMenyaringJenisKelaminSasaran() {
        assertEquals(List.of("Tulang", "Amang", "Anonim"),
                namaPanggilan(useCase.kamus(null, null, JenisKelamin.LAKI_LAKI)));
        assertEquals(List.of("Namboru", "Amang", "Anonim"),
                namaPanggilan(useCase.kamus(null, null, JenisKelamin.PEREMPUAN)));
    }

    @Test
    void daftarKondisiUrutPrioritasDanTanpaDuplikat() {
        assertEquals(List.of("K1", "K2", "K3"), useCase.daftarKondisi());
    }

    @Test
    void tentukanMenolakPenuturAtauLawanBicaraKosong() {
        assertThrows(ValidationException.class,
                () -> useCase.tentukan(null, JenisKelamin.PEREMPUAN, null, null));
        assertThrows(ValidationException.class,
                () -> useCase.tentukan(JenisKelamin.LAKI_LAKI, null, null, null));
    }

    @Test
    void tentukanMenyaringGenderKondisiDanUsia() throws ValidationException {
        JenisKelamin l = JenisKelamin.LAKI_LAKI;
        JenisKelamin p = JenisKelamin.PEREMPUAN;

        assertEquals(List.of("r2", "r1", "r3"), idRule(useCase.tentukan(l, p, null, null)));
        assertEquals(List.of("r2", "r3"), idRule(useCase.tentukan(l, p, "k1", null)));
        assertEquals(List.of("r2", "r1"), idRule(useCase.tentukan(l, p, " ", RelasiUsia.LEBIH_TUA)));
        assertEquals(List.of("r2"), idRule(useCase.tentukan(l, p, "K1", RelasiUsia.LEBIH_TUA)));
        assertEquals(List.of("r4"), idRule(useCase.tentukan(p, l, null, null)));
        assertEquals(List.of(), idRule(useCase.tentukan(l, l, null, null)));
    }
}
