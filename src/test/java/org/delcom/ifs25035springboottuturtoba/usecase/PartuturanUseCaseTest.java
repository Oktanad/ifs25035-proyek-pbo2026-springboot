package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

class PartuturanUseCaseTest {

    private static final JenisKelamin L = JenisKelamin.LAKI_LAKI;
    private static final JenisKelamin P = JenisKelamin.PEREMPUAN;

    private final Partuturan tulang = new Partuturan("T1", "Tulang", "Hula-hula", "L", "G1", "x");
    private final Partuturan nantulang = new Partuturan("T2", "Nantulang", "Hula-hula", "P", "G1", "x");
    private final Partuturan amang = new Partuturan("T3", "Amang", "Dongan Tubu", "L/P", "G1", "x");
    private final Partuturan anak = new Partuturan("T4", "Anak", null, null, "G2", "x");

    private IPartuturanRepository partuturanRepo;
    private IRulePartuturanRepository ruleRepo;
    private PartuturanUseCase useCase;

    private static RulePartuturan rule(String id, int prioritas, String kondisi,
                                       JenisKelamin a, JenisKelamin b, RelasiUsia usia) {
        return new RulePartuturan(id, prioritas, kondisi, "desk", a, b, usia, "a", "b", "kat", "cat");
    }

    @BeforeEach
    void setUp() {
        partuturanRepo = mock(IPartuturanRepository.class, Mockito.CALLS_REAL_METHODS);
        ruleRepo = mock(IRulePartuturanRepository.class, Mockito.CALLS_REAL_METHODS);
        doReturn(List.of(tulang, nantulang, amang, anak)).when(partuturanRepo).findAll();
        doReturn(List.of(
                rule("R1", 2, "K1", L, P, RelasiUsia.ANY),
                rule("R2", 1, "K1", L, P, RelasiUsia.LEBIH_TUA),
                rule("R3", 3, "K2", L, P, RelasiUsia.SEBAYA),
                rule("R4", 4, "K1", P, L, RelasiUsia.ANY),
                rule("R5", 5, "K3", L, L, RelasiUsia.ANY))).when(ruleRepo).findAll();
        useCase = new PartuturanUseCase(partuturanRepo, ruleRepo);
    }

    @Test
    void kamusTanpaSaringanMengembalikanSemua() {
        assertEquals(List.of(tulang, nantulang, amang, anak), useCase.kamus(null, null, null));
        assertEquals(4, useCase.kamus(" ", " ", null).size());
    }

    @Test
    void kamusMenyaringKataKunci() {
        assertEquals(List.of(tulang, nantulang), useCase.kamus("tulang", null, null));
    }

    @Test
    void kamusMenyaringKategori() {
        assertEquals(List.of(tulang, nantulang), useCase.kamus(null, "Hula", null));
    }

    @Test
    void kamusMenyaringJenisKelaminSasaran() {
        assertEquals(List.of(tulang, amang, anak), useCase.kamus(null, null, L));
        assertEquals(List.of(nantulang, amang, anak), useCase.kamus(null, null, P));
    }

    @Test
    void daftarKondisiUnikDanUrutPrioritas() {
        assertEquals(List.of("K1", "K2", "K3"), useCase.daftarKondisi());
    }

    @Test
    void tentukanMenolakBilaGenderBelumDipilih() {
        assertThrows(ValidationException.class, () -> useCase.tentukan(null, P, null, null));
        assertThrows(ValidationException.class, () -> useCase.tentukan(L, null, null, null));
    }

    @Test
    void tentukanTanpaKondisiDanUsiaMenampilkanSemuaUrutPrioritas() throws Exception {
        List<String> id = useCase.tentukan(L, P, null, null).stream().map(RulePartuturan::idRule).toList();
        assertEquals(List.of("R2", "R1", "R3"), id);
        assertEquals(3, useCase.tentukan(L, P, " ", null).size());
    }

    @Test
    void tentukanMenyaringKondisiTanpaMemperhatikanHurufBesar() throws Exception {
        List<String> id = useCase.tentukan(L, P, "k1", null).stream().map(RulePartuturan::idRule).toList();
        assertEquals(List.of("R2", "R1"), id);
    }

    @Test
    void tentukanMenyaringUsiaDanMenyertakanAny() throws Exception {
        assertEquals(List.of("R2", "R1"),
                useCase.tentukan(L, P, null, RelasiUsia.LEBIH_TUA).stream().map(RulePartuturan::idRule).toList());
        assertEquals(List.of("R1", "R3"),
                useCase.tentukan(L, P, null, RelasiUsia.SEBAYA).stream().map(RulePartuturan::idRule).toList());
    }
}
