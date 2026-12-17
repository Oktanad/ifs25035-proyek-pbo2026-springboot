package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menguji method default pada interface repository memakai implementasi di memori (tanpa Spring/DB). */
class RepositoryDefaultMethodsTest {

    // ---------- Marga ----------

    private static Marga marga(String id, String nama, String rumpun) {
        return new Marga(id, nama, rumpun, "Induk", null, "Jalur");
    }

    private static IMargaRepository margaRepo(Marga... data) {
        List<Marga> list = List.of(data);
        return new IMargaRepository() {
            public Marga save(Marga m) { return m; }
            public List<Marga> findAll() { return list; }
            public Marga findById(String id) { return null; }
            public Marga update(Marga m) { return m; }
            public void delete(String id) {
                // tidak dipakai pada tes ini
            }
        };
    }

    @Test
    void margaFindByNamaMenemukanDanTidak() {
        IMargaRepository repo = margaRepo(marga("1", "Rambe (Borbor)", "Borbor"), marga("2", "Sitorus", "Naimarata"));
        assertTrue(repo.findByNama("rambe").isPresent());
        assertTrue(repo.findByNama("Sitorus").isPresent());
        assertFalse(repo.findByNama("Tidak Ada").isPresent());
        assertFalse(repo.findByNama(null).isPresent());
    }

    @Test
    void margaFindByRumpunDanCari() {
        IMargaRepository repo = margaRepo(marga("1", "Rambe", "Borbor"), marga("2", "Sitorus", "Naimarata"));
        assertEquals(1, repo.findByRumpun(" borbor ").size());
        assertEquals(0, repo.findByRumpun(null).size());
        assertEquals(2, repo.cari(null).size());
        assertEquals(2, repo.cari("   ").size());
        assertEquals(1, repo.cari("SITO").size());
        assertEquals(0, repo.cari("zzz").size());
        assertEquals(2, repo.count());
    }

    // ---------- Padan ----------

    private static IPadanRepository padanRepo(Padan... data) {
        List<Padan> list = List.of(data);
        return new IPadanRepository() {
            public Padan save(Padan p) { return p; }
            public List<Padan> findAll() { return list; }
            public Padan findById(String id) { return null; }
            public Padan update(Padan p) { return p; }
            public void delete(String id) {
                // tidak dipakai pada tes ini
            }
        };
    }

    @Test
    void padanFindByMargaDanPasangan() {
        IPadanRepository repo = padanRepo(new Padan("1", "Simanjuntak", "Hutagalung", "Semua", "Ya", "-"));
        assertEquals(1, repo.findByMarga("simanjuntak").size());
        assertEquals(0, repo.findByMarga("Lain").size());
        assertEquals(0, repo.findByMarga(null).size());

        assertEquals("Hutagalung", repo.findPasangan("Simanjuntak", "Hutagalung").orElseThrow().margaB());
        assertTrue(repo.findPasangan("Hutagalung", "Simanjuntak").isPresent());
        assertFalse(repo.findPasangan("Simanjuntak", "Lain").isPresent());
        assertFalse(repo.findPasangan("Simanjuntak", null).isPresent());
        assertFalse(repo.findPasangan(null, "Hutagalung").isPresent());
    }

    // ---------- Partuturan ----------

    private static Partuturan tutur(String id, String nama) {
        return new Partuturan(id, nama, "Hula-hula", "L", "1", "Penjelasan");
    }

    private static IPartuturanRepository tuturRepo(Partuturan... data) {
        List<Partuturan> list = List.of(data);
        return new IPartuturanRepository() {
            public Partuturan save(Partuturan p) { return p; }
            public List<Partuturan> findAll() { return list; }
            public Partuturan findById(String id) { return null; }
            public Partuturan update(Partuturan p) { return p; }
            public void delete(String id) {
                // tidak dipakai pada tes ini
            }
        };
    }

    @Test
    void partuturanFindByNamaDanCari() {
        IPartuturanRepository repo = tuturRepo(tutur("1", "Tulang"), tutur("2", "Tulang Naposo"), tutur("3", "Amangboru"));
        assertTrue(repo.findByNama(" tulang ").isPresent());
        assertFalse(repo.findByNama("Nantulang").isPresent());
        assertFalse(repo.findByNama(null).isPresent());
        assertEquals(3, repo.cari(null).size());
        assertEquals(3, repo.cari("").size());
        assertEquals(2, repo.cari("TULANG").size());
        assertEquals(0, repo.cari("zzz").size());
    }

    // ---------- Rule partuturan ----------

    private static RulePartuturan rule(String id, int prioritas, String kondisi) {
        return new RulePartuturan(id, prioritas, kondisi, "desk", JenisKelamin.LAKI_LAKI,
                JenisKelamin.PEREMPUAN, RelasiUsia.ANY, "a", "b", "kat", "cat");
    }

    @Test
    void ruleFindByKondisiDanUrutPrioritas() {
        List<RulePartuturan> data = List.of(rule("r1", 3, "K1"), rule("r2", 1, "K2"), rule("r3", 2, "k1"));
        IRulePartuturanRepository repo = new IRulePartuturanRepository() {
            public RulePartuturan save(RulePartuturan r) { return r; }
            public List<RulePartuturan> findAll() { return data; }
            public RulePartuturan findById(String id) { return null; }
            public RulePartuturan update(RulePartuturan r) { return r; }
            public void delete(String id) {
                // tidak dipakai pada tes ini
            }
        };
        assertEquals(2, repo.findByKondisi("K1").size());
        assertEquals(0, repo.findByKondisi("X").size());
        List<RulePartuturan> urut = repo.findAllUrutPrioritas();
        assertEquals("r2", urut.get(0).idRule());
        assertEquals("r3", urut.get(1).idRule());
        assertEquals("r1", urut.get(2).idRule());
    }

    // ---------- Rumpun ----------

    @Test
    void rumpunFindByTeks() {
        List<Rumpun> data = List.of(new Rumpun("1", "Naimarata", "G", "L", "J", "M", "K"));
        IRumpunRepository repo = new IRumpunRepository() {
            public Rumpun save(Rumpun r) { return r; }
            public List<Rumpun> findAll() { return data; }
            public Rumpun findById(String id) { return null; }
            public Rumpun update(Rumpun r) { return r; }
            public void delete(String id) {
                // tidak dipakai pada tes ini
            }
        };
        assertTrue(repo.findByTeks("Naimarata").isPresent());
        assertTrue(repo.findByTeks("Guru Tatea Bulan (Naimarata)").isPresent());
        assertFalse(repo.findByTeks("Lain").isPresent());
        assertFalse(repo.findByTeks(null).isPresent());
    }

    // ---------- Silsilah ----------

    private static Silsilah sil(String id, String nama, String rumpun) {
        return new Silsilah(id, nama, rumpun, "Induk", 3, "A → B");
    }

    private static ISilsilahRepository silRepo(Silsilah... data) {
        List<Silsilah> list = List.of(data);
        return new ISilsilahRepository() {
            public Silsilah save(Silsilah s) { return s; }
            public List<Silsilah> findAll() { return list; }
            public Silsilah findById(String id) { return null; }
            public Silsilah update(Silsilah s) { return s; }
            public void delete(String id) {
                // tidak dipakai pada tes ini
            }
        };
    }

    @Test
    void silsilahCariDanFindByRumpun() {
        ISilsilahRepository repo = silRepo(sil("1", "Rambe", "Borbor"), sil("2", "Sitorus", "Naimarata"));
        assertEquals(2, repo.cari(null).size());
        assertEquals(2, repo.cari(" ").size());
        assertEquals(1, repo.cari("RAM").size());
        assertEquals(1, repo.findByRumpun("borbor").size());
        assertEquals(0, repo.findByRumpun(null).size());
    }

    @Test
    void silsilahFindUntukMarga() {
        ISilsilahRepository repo = silRepo(sil("1", "Daulay (Borbor)", "Borbor"), sil("2", "Daulay", "Naimarata"));

        // nama lengkap persis
        assertEquals("1", repo.findUntukMarga(marga("m", "Daulay (Borbor)", "Borbor")).orElseThrow().idSilsilah());
        // tidak persis, cocok nama dasar + rumpun
        assertEquals("1", repo.findUntukMarga(marga("m", "Daulay (Cabang)", "Borbor")).orElseThrow().idSilsilah());
        // nama dasar sama tetapi rumpun berbeda dan tidak ada nama persis
        assertFalse(repo.findUntukMarga(marga("m", "Daulay (Cabang)", "Lain")).isPresent());
        assertFalse(repo.findUntukMarga(marga("m", "Tidak Ada", "Borbor")).isPresent());
    }

    // ---------- IRepository ----------

    @Test
    void findByDanCountMemakaiFindAll() {
        IMargaRepository repo = margaRepo(marga("1", "A", "X"), marga("2", "B", "Y"), marga("3", "C", "X"));
        assertEquals(3, repo.count());
        assertEquals(2, repo.findBy(m -> m.rumpunUtama().equals("X")).size());
    }
}
