package org.delcom.ifs25035springboottuturtoba.domain.entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntitasTest {

    // ---------- Marga ----------

    @Test
    void margaNamaDasarMembuangKeteranganKurung() {
        assertEquals("Rambe", new Marga("m", "Rambe (Borbor)", "r", null, null, "j").namaDasar());
        assertEquals("Sitorus", new Marga("m", "Sitorus", "r", null, null, "j").namaDasar());
        assertEquals("(Aneh)", new Marga("m", "(Aneh)", "r", null, null, "j").namaDasar());
    }

    @Test
    void margaPunyaNamaCocokNamaLengkapAtauDasar() {
        Marga m = new Marga("m", "Rambe (Borbor)", "r", null, null, "j");
        assertTrue(m.punyaNama("rambe (borbor)"));
        assertTrue(m.punyaNama("  RAMBE "));
        assertFalse(m.punyaNama("Sitorus"));
        assertFalse(m.punyaNama(null));
        assertFalse(m.punyaNama("   "));
    }

    @Test
    void margaDaftarCabang() {
        assertTrue(new Marga("m", "A", "r", null, null, "j").daftarCabang().isEmpty());
        assertTrue(new Marga("m", "A", "r", null, " ", "j").daftarCabang().isEmpty());
        assertEquals(List.of("Pane", "Boltok"),
                new Marga("m", "A", "r", null, "Pane, Boltok,", "j").daftarCabang());
    }

    // ---------- Padan ----------

    private static Padan padan(String a, String b, String seluruh) {
        return new Padan("p", a, b, null, seluruh, null);
    }

    @Test
    void padanSeluruhKeturunan() {
        assertTrue(padan("A", "B", " Ya, semua").seluruhKeturunan());
        assertFalse(padan("A", "B", "Tidak").seluruhKeturunan());
        assertFalse(padan("A", "B", null).seluruhKeturunan());
    }

    @Test
    void padanMelibatkanDanPasanganDari() {
        Padan p = padan("Sitorus", "Rambe", "Ya");
        assertTrue(p.melibatkan(" sitorus "));
        assertTrue(p.melibatkan("RAMBE"));
        assertFalse(p.melibatkan("Lain"));
        assertFalse(p.melibatkan(null));

        assertEquals("Rambe", p.pasanganDari("sitorus"));
        assertEquals("Sitorus", p.pasanganDari("Rambe"));
        assertNull(p.pasanganDari("Lain"));
        assertNull(p.pasanganDari(null));
    }

    @Test
    void padanMenyangkutDanPihakLain() {
        Padan p = padan("Sitorus Pane", "Rambe (Borbor)", "Ya");
        assertTrue(p.menyangkut("Sitorus"));
        assertTrue(p.menyangkut("Sitorus Pane Boltok"));
        assertTrue(p.menyangkut("rambe"));
        assertFalse(p.menyangkut("Lain"));
        assertFalse(p.menyangkut(null));
        assertFalse(p.menyangkut("  "));

        assertEquals("Rambe (Borbor)", p.pihakLain("Sitorus"));
        assertEquals("Sitorus Pane", p.pihakLain("Rambe"));
        assertTrue(new Padan("p", null, "Rambe", null, null, null).menyangkut("Rambe"));
    }

    // ---------- Rumpun ----------

    @Test
    void rumpunCocok() {
        Rumpun r = new Rumpun("r", "Naimarata", null, null, null, null, null);
        assertTrue(r.cocok("naimarata"));
        assertTrue(r.cocok("Guru Tatea Bulan (Naimarata)"));
        assertFalse(r.cocok("Lain"));
        assertFalse(r.cocok(null));
        assertFalse(r.cocok(" "));
    }

    // ---------- Silsilah ----------

    @Test
    void silsilahNamaDasarDanLangkahJalur() {
        Silsilah s = new Silsilah("s", "Rambe (Borbor)", "r", null, 2, "Si Raja Batak → Rambe → ");
        assertEquals("Rambe", s.namaDasar());
        assertEquals("Sitorus", new Silsilah("s", "Sitorus", "r", null, 1, "x").namaDasar());
        assertEquals(List.of("Si Raja Batak", "Rambe"), s.langkahJalur());
    }

    // ---------- JenisKelamin ----------

    @Test
    void jenisKelaminDariKode() {
        assertEquals(JenisKelamin.LAKI_LAKI, JenisKelamin.dariKode("l"));
        assertEquals(JenisKelamin.PEREMPUAN, JenisKelamin.dariKode(" P "));
        assertEquals("Laki-laki", JenisKelamin.LAKI_LAKI.getLabel());
        assertEquals("Perempuan", JenisKelamin.PEREMPUAN.getLabel());
        assertThrows(IllegalArgumentException.class, () -> JenisKelamin.dariKode("x"));
        assertThrows(IllegalArgumentException.class, () -> JenisKelamin.dariKode(null));
    }

    // ---------- PesanChat ----------

    @Test
    void pesanChatPabrikDanPengirim() {
        assertEquals("system", PesanChat.sistem("a").peran());
        assertEquals("user", PesanChat.pengguna("b").peran());
        assertEquals("assistant", PesanChat.asisten("c").peran());
        assertEquals("c", PesanChat.asisten("c").isi());
        assertTrue(PesanChat.pengguna("b").dariPengguna());
        assertFalse(PesanChat.asisten("c").dariPengguna());
    }

    // ---------- User dan Role ----------

    @Test
    void userMenyimpanDanMengubahData() {
        User u = new User(1, "budi", "hash", "Budi", Role.USER, null);
        assertEquals(1, u.getId());
        assertEquals("budi", u.getUsername());
        assertEquals(Role.USER, u.getRole());
        assertNull(u.getPhotoPath());

        u.setId(7);
        u.setPasswordHash("hash2");
        u.setFullName("Budi S");
        u.setPhotoPath("/uploads/a.png");
        assertEquals(7, u.getId());
        assertEquals("hash2", u.getPasswordHash());
        assertEquals("Budi S", u.getFullName());
        assertEquals("/uploads/a.png", u.getPhotoPath());
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
    }
}
