package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;

class JdbcRepositoryTest {

    private final DataSource ds = DbUji.baru();

    @Test
    void rumpun() throws EntityNotFoundException {
        JdbcRumpunRepository repo = new JdbcRumpunRepository(ds);
        repo.save(new Rumpun("R1", "Naimarata", "g", "l", "j", "m", "k"));
        repo.save(new Rumpun("R2", "Lontung", null, null, null, null, null));
        assertEquals(2, repo.findAll().size());
        assertEquals("Naimarata", repo.findById("R1").nama());

        repo.update(new Rumpun("R1", "Naimarata Baru", "g", "l", "j", "m", "k"));
        assertEquals("Naimarata Baru", repo.findById("R1").nama());

        repo.delete("R2");
        assertEquals(1, repo.count());
        assertThrows(EntityNotFoundException.class, () -> repo.findById("R2"));
        assertThrows(EntityNotFoundException.class, () -> repo.delete("R2"));
        assertThrows(EntityNotFoundException.class,
                () -> repo.update(new Rumpun("R9", "x", null, null, null, null, null)));
    }

    @Test
    void marga() throws EntityNotFoundException {
        JdbcMargaRepository repo = new JdbcMargaRepository(ds);
        repo.save(new Marga("M1", "Lubis", "Lontung", "Lubis", null, "A → B"));
        repo.save(new Marga("M2", "Rambe (Borbor)", "Borbor", null, "x, y", "A → C"));
        assertEquals(2, repo.findAll().size());
        assertEquals("Lubis", repo.findById("M1").nama());

        repo.update(new Marga("M1", "Lubis Baru", "Lontung", "Lubis", null, "A → B"));
        assertEquals("Lubis Baru", repo.findById("M1").nama());

        repo.delete("M2");
        assertEquals(1, repo.count());
        assertThrows(EntityNotFoundException.class, () -> repo.findById("M2"));
        assertThrows(EntityNotFoundException.class,
                () -> repo.update(new Marga("M9", "x", "y", null, null, "j")));
    }

    @Test
    void silsilah() throws EntityNotFoundException {
        JdbcSilsilahRepository repo = new JdbcSilsilahRepository(ds);
        repo.save(new Silsilah("S1", "Lubis", "Lontung", "Lubis", 4, "A → B"));
        assertEquals(4, repo.findById("S1").generasiKe());

        repo.update(new Silsilah("S1", "Lubis", "Lontung", "Lubis", 6, "A → B"));
        assertEquals(6, repo.findById("S1").generasiKe());

        repo.delete("S1");
        assertEquals(0, repo.count());
        assertThrows(EntityNotFoundException.class,
                () -> repo.update(new Silsilah("S9", "x", null, null, 1, "j")));
    }

    @Test
    void partuturan() throws EntityNotFoundException {
        JdbcPartuturanRepository repo = new JdbcPartuturanRepository(ds);
        repo.save(new Partuturan("T1", "Tulang", "Hula-hula", "L", "+1", "paman"));
        assertEquals("Tulang", repo.findById("T1").namaPanggilan());

        repo.update(new Partuturan("T1", "Tulang Naposo", "Hula-hula", "L", "0", "sepupu"));
        assertEquals("Tulang Naposo", repo.findById("T1").namaPanggilan());

        repo.delete("T1");
        assertEquals(0, repo.count());
        assertThrows(EntityNotFoundException.class,
                () -> repo.update(new Partuturan("T9", "x", null, null, null, null)));
    }

    @Test
    void rulePartuturan() throws EntityNotFoundException {
        JdbcRulePartuturanRepository repo = new JdbcRulePartuturanRepository(ds);
        repo.save(rule("R1", 2));
        repo.save(rule("R2", 1));
        RulePartuturan baca = repo.findById("R1");
        assertEquals(JenisKelamin.LAKI_LAKI, baca.genderA());
        assertEquals(RelasiUsia.ANY, baca.relasiUsia());
        assertEquals("R2", repo.findAllUrutPrioritas().get(0).idRule());

        repo.update(rule("R1", 9));
        assertEquals(9, repo.findById("R1").prioritas());

        repo.delete("R2");
        assertEquals(1, repo.count());
        assertThrows(EntityNotFoundException.class, () -> repo.update(rule("R9", 1)));
    }

    private static RulePartuturan rule(String id, int prioritas) {
        return new RulePartuturan(id, prioritas, "K", "d", JenisKelamin.LAKI_LAKI,
                JenisKelamin.PEREMPUAN, RelasiUsia.ANY, "a", "b", "k", "c");
    }

    @Test
    void padan() throws EntityNotFoundException {
        JdbcPadanRepository repo = new JdbcPadanRepository(ds);
        repo.save(new Padan("P1", "Lubis", "Harahap", "Induk", "Ya", "ket"));
        assertEquals("Harahap", repo.findById("P1").margaB());
        assertTrue(repo.findPasangan("Harahap", "Lubis").isPresent());

        repo.update(new Padan("P1", "Lubis", "Siregar", "Induk", "Tidak", "ket"));
        assertEquals("Siregar", repo.findById("P1").margaB());

        repo.delete("P1");
        assertEquals(0, repo.count());
        assertThrows(EntityNotFoundException.class,
                () -> repo.update(new Padan("P9", "a", "b", null, null, null)));
    }

    @Test
    void user() throws EntityNotFoundException {
        JdbcUserRepository repo = new JdbcUserRepository(ds);
        User budi = repo.save("budi", "hash", "Budi", Role.USER);
        assertTrue(budi.id() > 0);
        assertEquals("Budi", repo.findByUsername("budi").orElseThrow().fullName());
        assertTrue(repo.findByUsername("tidak-ada").isEmpty());
        assertEquals(1, repo.findAll().size());

        repo.updateProfile(budi.id(), "Budi S", "hash2");
        repo.updatePhoto(budi.id(), "foto.png");
        User baca = repo.findById(budi.id());
        assertEquals("Budi S", baca.fullName());
        assertEquals("hash2", baca.passwordHash());
        assertEquals("foto.png", baca.photoPath());

        repo.update(baca.denganProfil("Budi T", "hash3"));
        assertEquals("Budi T", repo.findById(budi.id()).fullName());

        repo.delete(budi.id());
        assertEquals(0, repo.count());
        int idHilang = budi.id();
        assertThrows(EntityNotFoundException.class, () -> repo.findById(idHilang));
        assertThrows(EntityNotFoundException.class, () -> repo.delete(idHilang));
        assertThrows(EntityNotFoundException.class, () -> repo.updatePhoto(idHilang, "x"));
        assertThrows(EntityNotFoundException.class, () -> repo.updateProfile(idHilang, "x", "y"));
    }
}