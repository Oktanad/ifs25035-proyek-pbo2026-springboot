package org.delcom.ifs25035springboottuturtoba.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.junit.jupiter.api.Test;

/** Menguji method default pada interface repository memakai data tiruan. */
class RepositoryDefaultTest {

    private static Marga marga(String nama, String rumpun) {
        return new Marga("M-" + nama, nama, rumpun, "Induk", null, "jalur");
    }

    @Test
    void margaRepository() {
        IMargaRepository repo = mock(IMargaRepository.class, CALLS_REAL_METHODS);
        doReturn(List.of(marga("Lubis", "Lontung"), marga("Rambe (Borbor)", "Borbor"))).when(repo).findAll();

        assertEquals("Lubis", repo.findByNama("lubis").orElseThrow().nama());
        assertTrue(repo.findByNama("Siregar").isEmpty());
        assertEquals(1, repo.findByRumpun("borbor").size());
        assertEquals(2, repo.cari(null).size());
        assertEquals(2, repo.cari(" ").size());
        assertEquals(1, repo.cari("ramb").size());
        assertEquals(2, repo.count());
    }

    @Test
    void padanRepository() {
        Padan p = new Padan("P1", "Lubis", "Harahap", "c", "Ya", "k");
        IPadanRepository repo = mock(IPadanRepository.class, CALLS_REAL_METHODS);
        doReturn(List.of(p)).when(repo).findAll();

        assertEquals(1, repo.findByMarga("Lubis").size());
        assertTrue(repo.findByMarga("Siregar").isEmpty());
        assertTrue(repo.findPasangan("Lubis", "harahap").isPresent());
        assertTrue(repo.findPasangan("Harahap", "Lubis").isPresent());
        assertTrue(repo.findPasangan("Lubis", "Siregar").isEmpty());
        assertTrue(repo.findPasangan("Lubis", null).isEmpty());
    }

    @Test
    void partuturanRepository() {
        Partuturan tulang = new Partuturan("T1", "Tulang", "kat", "L", "G+1", "p");
        Partuturan naposo = new Partuturan("T2", "Tulang Naposo", "kat", "L/P", "G0", "p");
        IPartuturanRepository repo = mock(IPartuturanRepository.class, CALLS_REAL_METHODS);
        doReturn(List.of(tulang, naposo)).when(repo).findAll();

        assertEquals("T1", repo.findByNama(" tulang ").orElseThrow().idTutur());
        assertTrue(repo.findByNama(null).isEmpty());
        assertEquals(2, repo.cari("tulang").size());
        assertEquals(2, repo.cari("").size());
        assertEquals(1, repo.cari("naposo").size());
    }

    @Test
    void ruleRepository() {
        RulePartuturan lambat = rule("R1", 5, "K1");
        RulePartuturan cepat = rule("R2", 1, "K2");
        IRulePartuturanRepository repo = mock(IRulePartuturanRepository.class, CALLS_REAL_METHODS);
        doReturn(List.of(lambat, cepat)).when(repo).findAll();

        assertEquals(1, repo.findByKondisi("k1").size());
        assertEquals("R2", repo.findAllUrutPrioritas().get(0).idRule());
    }

    private static RulePartuturan rule(String id, int prioritas, String kode) {
        return new RulePartuturan(id, prioritas, kode, "d", JenisKelamin.LAKI_LAKI,
                JenisKelamin.PEREMPUAN, RelasiUsia.ANY, "a", "b", "kat", "cat");
    }

    @Test
    void rumpunRepository() {
        Rumpun r = new Rumpun("R1", "Naimarata", "g", "l", "j", "m", "k");
        IRumpunRepository repo = mock(IRumpunRepository.class, CALLS_REAL_METHODS);
        doReturn(List.of(r)).when(repo).findAll();

        assertTrue(repo.findByTeks("Guru (Naimarata)").isPresent());
        assertTrue(repo.findByTeks("Lontung").isEmpty());
    }

    @Test
    void silsilahRepository() {
        Silsilah rambe = new Silsilah("S1", "Rambe (Borbor)", "Borbor", "I", 3, "A → B");
        Silsilah daulay = new Silsilah("S2", "Daulay", "Lontung", "I", 2, "A → C");
        ISilsilahRepository repo = mock(ISilsilahRepository.class, CALLS_REAL_METHODS);
        doReturn(List.of(rambe, daulay)).when(repo).findAll();

        assertEquals(2, repo.cari(null).size());
        assertEquals(1, repo.cari("daul").size());
        assertEquals(1, repo.findByRumpun("lontung").size());
        assertEquals("S1", repo.findUntukMarga(marga("Rambe (Borbor)", "Borbor")).orElseThrow().idSilsilah());
        assertEquals("S1", repo.findUntukMarga(marga("Rambe", "Borbor")).orElseThrow().idSilsilah());
        assertTrue(repo.findUntukMarga(marga("Daulay (Borbor)", "Borbor")).isEmpty());
    }
}