package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menguji method default pada interface repository memakai repository tiruan di memori. */
class RepositoryDefaultMethodTest {

    // ---------- repository tiruan ----------

    abstract static class Dasar<T, ID> implements IRepository<T, ID> {
        final List<T> data = new ArrayList<>();

        @Override
        public List<T> findAll() {
            return data;
        }

        @Override
        public T findById(ID id) throws EntityNotFoundException {
            throw new EntityNotFoundException("tidak ada");
        }

        @Override
        public T update(T entity) {
            return entity;
        }

        @Override
        public void delete(ID id) {
            // tidak dipakai dalam tes ini
        }
    }

    static class FakeMarga extends Dasar<Marga, String> implements IMargaRepository {
        @Override
        public Marga save(Marga marga) {
            data.add(marga);
            return marga;
        }
    }

    static class FakePadan extends Dasar<Padan, String> implements IPadanRepository {
        @Override
        public Padan save(Padan padan) {
            data.add(padan);
            return padan;
        }
    }

    static class FakePartuturan extends Dasar<Partuturan, String> implements IPartuturanRepository {
        @Override
        public Partuturan save(Partuturan partuturan) {
            data.add(partuturan);
            return partuturan;
        }
    }

    static class FakeRule extends Dasar<RulePartuturan, String> implements IRulePartuturanRepository {
        @Override
        public RulePartuturan save(RulePartuturan rule) {
            data.add(rule);
            return rule;
        }
    }

    static class FakeRumpun extends Dasar<Rumpun, String> implements IRumpunRepository {
        @Override
        public Rumpun save(Rumpun rumpun) {
            data.add(rumpun);
            return rumpun;
        }
    }

    static class FakeSilsilah extends Dasar<Silsilah, String> implements ISilsilahRepository {
        @Override
        public Silsilah save(Silsilah silsilah) {
            data.add(silsilah);
            return silsilah;
        }
    }

    // ---------- pembuat data ----------

    private static Marga marga(String nama, String rumpun) {
        return new Marga("M-" + nama, nama, rumpun, "Induk", null, "jalur");
    }

    private static Padan padan(String a, String b) {
        return new Padan("P-" + a + b, a, b, "cakupan", "Ya", "keterangan");
    }

    private static Partuturan tutur(String nama) {
        return new Partuturan("T-" + nama, nama, "Dalihan", "L/P", "0", "penjelasan");
    }

    private static RulePartuturan rule(String id, int prioritas, String kode) {
        return new RulePartuturan(id, prioritas, kode, "deskripsi", JenisKelamin.LAKI_LAKI,
                JenisKelamin.PEREMPUAN, RelasiUsia.ANY, "a", "b", "kategori", "catatan");
    }

    private static Rumpun rumpun(String nama) {
        return new Rumpun("R-" + nama, nama, "golongan", "leluhur", "jalur", "induk", "adat");
    }

    private static Silsilah silsilah(String nama, String rumpun) {
        return new Silsilah("S-" + nama, nama, rumpun, "Induk", 3, "Si Raja Batak → " + nama);
    }

    // ---------- IRepository ----------

    @Test
    void countDanFindByBekerja() {
        FakeMarga repo = new FakeMarga();
        repo.save(marga("A", "X"));
        repo.save(marga("B", "X"));

        assertEquals(2, repo.count());
        assertEquals(1, repo.findBy(m -> m.nama().equals("A")).size());
    }

    // ---------- IMargaRepository ----------

    @Test
    void margaFindByNama() {
        FakeMarga repo = new FakeMarga();
        repo.save(marga("Rambe (Borbor)", "Lontung"));

        assertTrue(repo.findByNama("Rambe").isPresent());
        assertFalse(repo.findByNama("Xyz").isPresent());
    }

    @Test
    void margaFindByRumpun() {
        FakeMarga repo = new FakeMarga();
        repo.save(marga("Rambe", "Lontung"));

        assertEquals(1, repo.findByRumpun("  lontung ").size());
        assertTrue(repo.findByRumpun(null).isEmpty());
    }

    @Test
    void margaCari() {
        FakeMarga repo = new FakeMarga();
        repo.save(marga("Rambe", "Lontung"));
        repo.save(marga("Sitorus", "Sumba"));

        assertEquals(2, repo.cari(null).size());
        assertEquals(2, repo.cari("   ").size());
        assertEquals(1, repo.cari(" AMB ").size());
    }

    // ---------- IPadanRepository ----------

    @Test
    void padanFindByMargaDanPasangan() {
        FakePadan repo = new FakePadan();
        repo.save(padan("Sitorus", "Sirait"));

        assertEquals(1, repo.findByMarga("Sitorus").size());
        assertTrue(repo.findPasangan("Sitorus", "Sirait").isPresent());
        assertTrue(repo.findPasangan("Sirait", "Sitorus").isPresent());
        assertFalse(repo.findPasangan("Sitorus", null).isPresent());
        assertFalse(repo.findPasangan("Lain", "Sirait").isPresent());
    }

    // ---------- IPartuturanRepository ----------

    @Test
    void partuturanFindByNama() {
        FakePartuturan repo = new FakePartuturan();
        repo.save(tutur("Tulang"));

        assertFalse(repo.findByNama(null).isPresent());
        assertTrue(repo.findByNama(" tulang ").isPresent());
        assertFalse(repo.findByNama("zzz").isPresent());
    }

    @Test
    void partuturanCari() {
        FakePartuturan repo = new FakePartuturan();
        repo.save(tutur("Tulang"));
        repo.save(tutur("Tulang Naposo"));
        repo.save(tutur("Namboru"));

        assertEquals(3, repo.cari(null).size());
        assertEquals(3, repo.cari("  ").size());
        assertEquals(2, repo.cari("tulang").size());
    }

    // ---------- IRulePartuturanRepository ----------

    @Test
    void ruleFindByKondisiDanUrutPrioritas() {
        FakeRule repo = new FakeRule();
        repo.save(rule("r3", 3, "K1"));
        repo.save(rule("r1", 1, "k2"));
        repo.save(rule("r2", 2, "K1"));

        assertEquals(2, repo.findByKondisi("k1").size());
        List<RulePartuturan> urut = repo.findAllUrutPrioritas();
        assertEquals("r1", urut.get(0).idRule());
        assertEquals("r2", urut.get(1).idRule());
        assertEquals("r3", urut.get(2).idRule());
    }

    // ---------- IRumpunRepository ----------

    @Test
    void rumpunFindByTeks() {
        FakeRumpun repo = new FakeRumpun();
        repo.save(rumpun("Naimarata"));

        assertTrue(repo.findByTeks("Naimarata").isPresent());
        assertTrue(repo.findByTeks("Guru Tatea Bulan (Naimarata)").isPresent());
        assertFalse(repo.findByTeks("zzz").isPresent());
        assertFalse(repo.findByTeks(null).isPresent());
    }

    // ---------- ISilsilahRepository ----------

    @Test
    void silsilahCari() {
        FakeSilsilah repo = new FakeSilsilah();
        repo.save(silsilah("Daulay", "Naimarata"));
        repo.save(silsilah("Simatupang", "Lontung"));

        assertEquals(2, repo.cari(null).size());
        assertEquals(2, repo.cari(" ").size());
        assertEquals(1, repo.cari("DAU").size());
    }

    @Test
    void silsilahFindByRumpun() {
        FakeSilsilah repo = new FakeSilsilah();
        repo.save(silsilah("Daulay", "Naimarata"));

        assertEquals(1, repo.findByRumpun(" naimarata ").size());
        assertTrue(repo.findByRumpun(null).isEmpty());
    }

    @Test
    void silsilahFindUntukMarga() {
        FakeSilsilah repo = new FakeSilsilah();
        repo.save(silsilah("Daulay (Borbor)", "Naimarata"));
        repo.save(silsilah("Simatupang", "Lontung"));

        // nama lengkap sama persis
        assertTrue(repo.findUntukMarga(marga("Daulay (Borbor)", "Naimarata")).isPresent());
        // nama dasar sama dan rumpun sama
        assertTrue(repo.findUntukMarga(marga("Daulay", "Naimarata")).isPresent());
        // nama dasar sama tetapi rumpun berbeda
        assertFalse(repo.findUntukMarga(marga("Daulay", "Lontung")).isPresent());
        // tidak ada yang cocok sama sekali
        assertFalse(repo.findUntukMarga(marga("Lain", "Naimarata")).isPresent());
    }
}