package org.delcom.ifs25035springboottuturtoba.adapter.repository;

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
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Memakai konteks Spring yang sama dengan tes lain (H2 di memori). Semua data uji dihapus setelah tiap tes. */
@SpringBootTest
class RepositoryIntegrationTest {

    private static final String USERNAME = "uji-repo-user";

    @Autowired
    private IUserRepository users;
    @Autowired
    private IMargaRepository margaRepo;
    @Autowired
    private IRumpunRepository rumpunRepo;
    @Autowired
    private ISilsilahRepository silsilahRepo;
    @Autowired
    private IPartuturanRepository partuturanRepo;
    @Autowired
    private IRulePartuturanRepository ruleRepo;
    @Autowired
    private IPadanRepository padanRepo;

    @AfterEach
    void bersihkan() {
        users.findByUsername(USERNAME).ifPresent(u -> hapusUser(u.getId()));
        hapusJikaAda(() -> margaRepo.delete("UJI_M"));
        hapusJikaAda(() -> rumpunRepo.delete("UJI_R"));
        hapusJikaAda(() -> silsilahRepo.delete("UJI_S"));
        hapusJikaAda(() -> partuturanRepo.delete("UJI_T"));
        hapusJikaAda(() -> ruleRepo.delete("UJI_RL"));
        hapusJikaAda(() -> padanRepo.delete("UJI_P"));
    }

    private interface Aksi {
        void jalankan() throws EntityNotFoundException;
    }

    private void hapusUser(int id) {
        hapusJikaAda(() -> users.delete(id));
    }

    private static void hapusJikaAda(Aksi aksi) {
        try {
            aksi.jalankan();
        } catch (EntityNotFoundException _) {
            // memang belum ada, tidak perlu dibersihkan
        }
    }

    // ---------- User ----------

    @Test
    void userDisimpanDiubahDanDihapus() throws EntityNotFoundException {
        User baru = users.save(USERNAME, "hash-1", "Uji Satu", Role.USER);
        assertTrue(baru.getId() > 0);
        assertNull(baru.getPhotoPath());

        assertEquals(baru.getId(), users.findByUsername(USERNAME).orElseThrow().getId());
        assertEquals("Uji Satu", users.findById(baru.getId()).getFullName());
        assertTrue(users.findAll().stream().anyMatch(u -> u.getId() == baru.getId()));
        assertTrue(users.findByUsername("tidak-ada-sama-sekali").isEmpty());

        users.updateProfile(baru.getId(), "Uji Dua", "hash-2");
        users.updatePhoto(baru.getId(), "/uploads/uji.png");
        User sesudah = users.findById(baru.getId());
        assertEquals("Uji Dua", sesudah.getFullName());
        assertEquals("hash-2", sesudah.getPasswordHash());
        assertEquals("/uploads/uji.png", sesudah.getPhotoPath());
        assertEquals(Role.USER, sesudah.getRole());

        sesudah.setFullName("Uji Tiga");
        sesudah.setPhotoPath(null);
        users.update(sesudah);
        assertEquals("Uji Tiga", users.findById(baru.getId()).getFullName());
        assertNull(users.findById(baru.getId()).getPhotoPath());

        users.delete(baru.getId());
        assertThrows(EntityNotFoundException.class, () -> users.findById(baru.getId()));
    }

    @Test
    void operasiUserYangTidakDitemukanMelempar() {
        User hantu = new User(987654, "hantu", "h", "Hantu", Role.USER, null);
        assertThrows(EntityNotFoundException.class, () -> users.findById(987654));
        assertThrows(EntityNotFoundException.class, () -> users.update(hantu));
        assertThrows(EntityNotFoundException.class, () -> users.delete(987654));
        assertThrows(EntityNotFoundException.class, () -> users.updateProfile(987654, "x", "y"));
        assertThrows(EntityNotFoundException.class, () -> users.updatePhoto(987654, "z"));
    }

    // ---------- Tabel data (CRUD) ----------

    @Test
    void margaCrud() throws EntityNotFoundException {
        int sebelum = margaRepo.count();
        margaRepo.save(new Marga("UJI_M", "Uji", "Naimarata", null, "Pane", "jalur"));
        assertEquals(sebelum + 1, margaRepo.count());
        assertEquals("Uji", margaRepo.findById("UJI_M").nama());
        assertTrue(margaRepo.findByNama("uji").isPresent());

        margaRepo.update(new Marga("UJI_M", "Uji Baru", "Naimarata", "Induk", null, "jalur 2"));
        Marga sesudah = margaRepo.findById("UJI_M");
        assertEquals("Uji Baru", sesudah.nama());
        assertEquals("Induk", sesudah.margaInduk());

        margaRepo.delete("UJI_M");
        assertEquals(sebelum, margaRepo.count());
    }

    @Test
    void rumpunCrud() throws EntityNotFoundException {
        rumpunRepo.save(new Rumpun("UJI_R", "Rumpun Uji", "G", "L", "J", "M", "K"));
        assertEquals("Rumpun Uji", rumpunRepo.findById("UJI_R").nama());
        assertTrue(rumpunRepo.findByTeks("Rumpun Uji").isPresent());

        rumpunRepo.update(new Rumpun("UJI_R", "Rumpun Uji 2", "G2", "L2", "J2", "M2", "K2"));
        assertEquals("Rumpun Uji 2", rumpunRepo.findById("UJI_R").nama());
        assertEquals("K2", rumpunRepo.findById("UJI_R").keteranganAdat());

        rumpunRepo.delete("UJI_R");
        assertThrows(EntityNotFoundException.class, () -> rumpunRepo.findById("UJI_R"));
    }

    @Test
    void silsilahCrud() throws EntityNotFoundException {
        silsilahRepo.save(new Silsilah("UJI_S", "Uji", "Naimarata", null, 2, "A → B"));
        assertEquals(2, silsilahRepo.findById("UJI_S").generasiKe());

        silsilahRepo.update(new Silsilah("UJI_S", "Uji", "Naimarata", "Induk", 5, "A → C"));
        Silsilah sesudah = silsilahRepo.findById("UJI_S");
        assertEquals(5, sesudah.generasiKe());
        assertEquals("Induk", sesudah.margaInduk());

        silsilahRepo.delete("UJI_S");
        assertThrows(EntityNotFoundException.class, () -> silsilahRepo.findById("UJI_S"));
    }

    @Test
    void partuturanCrudDanPesanTidakDitemukan() throws EntityNotFoundException {
        partuturanRepo.save(new Partuturan("UJI_T", "Panggilan Uji", "Hula-hula", "L", "-1", "p"));
        assertTrue(partuturanRepo.findByNama("panggilan uji").isPresent());

        partuturanRepo.update(new Partuturan("UJI_T", "Panggilan Uji 2", "Boru", "P", "0", "p2"));
        assertEquals("Panggilan Uji 2", partuturanRepo.findById("UJI_T").namaPanggilan());

        partuturanRepo.delete("UJI_T");
        EntityNotFoundException e = assertThrows(EntityNotFoundException.class,
                () -> partuturanRepo.findById("UJI_T"));
        assertTrue(e.getMessage().contains("Partuturan dengan ID UJI_T tidak ditemukan"), e.getMessage());
    }

    @Test
    void ruleCrud() throws EntityNotFoundException {
        ruleRepo.save(new RulePartuturan("UJI_RL", 99, "KUJI", "d", JenisKelamin.LAKI_LAKI,
                JenisKelamin.PEREMPUAN, RelasiUsia.LEBIH_TUA, "a", "b", "Boru", "c"));
        assertEquals(RelasiUsia.LEBIH_TUA, ruleRepo.findById("UJI_RL").relasiUsia());
        assertEquals(1, ruleRepo.findByKondisi("kuji").size());

        ruleRepo.update(new RulePartuturan("UJI_RL", 98, "KUJI", "d2", JenisKelamin.PEREMPUAN,
                JenisKelamin.LAKI_LAKI, RelasiUsia.SEBAYA, "a2", "b2", null, null));
        RulePartuturan sesudah = ruleRepo.findById("UJI_RL");
        assertEquals(JenisKelamin.PEREMPUAN, sesudah.genderA());
        assertEquals(RelasiUsia.SEBAYA, sesudah.relasiUsia());
        assertEquals(98, sesudah.prioritas());

        ruleRepo.delete("UJI_RL");
        assertThrows(EntityNotFoundException.class, () -> ruleRepo.findById("UJI_RL"));
    }

    @Test
    void padanCrud() throws EntityNotFoundException {
        padanRepo.save(new Padan("UJI_P", "Uji A", "Uji B", "Penuh", "Ya", "k"));
        assertEquals(1, padanRepo.findByMarga("uji a").size());
        assertTrue(padanRepo.findPasangan("Uji A", "Uji B").isPresent());

        padanRepo.update(new Padan("UJI_P", "Uji A", "Uji C", "Sebagian", "Tidak", "k2"));
        Padan sesudah = padanRepo.findById("UJI_P");
        assertEquals("Uji C", sesudah.margaB());
        assertEquals("Tidak", sesudah.mencakupSeluruh());

        padanRepo.delete("UJI_P");
        assertThrows(EntityNotFoundException.class, () -> padanRepo.findById("UJI_P"));
    }

    @Test
    void updateDanDeleteDataTakAdaMelempar() {
        assertThrows(EntityNotFoundException.class,
                () -> margaRepo.update(new Marga("TIDAK_ADA", "x", "y", null, null, "z")));
        assertThrows(EntityNotFoundException.class, () -> margaRepo.delete("TIDAK_ADA"));
        assertThrows(EntityNotFoundException.class,
                () -> rumpunRepo.update(new Rumpun("TIDAK_ADA", "x", null, null, null, null, null)));
        assertThrows(EntityNotFoundException.class,
                () -> silsilahRepo.update(new Silsilah("TIDAK_ADA", "x", "y", null, 1, "z")));
        assertThrows(EntityNotFoundException.class,
                () -> partuturanRepo.update(new Partuturan("TIDAK_ADA", "x", null, null, null, null)));
        assertThrows(EntityNotFoundException.class,
                () -> padanRepo.update(new Padan("TIDAK_ADA", "x", "y", null, null, null)));
    }
}
