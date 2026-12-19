package org.delcom.ifs25035springboottuturtoba.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.junit.jupiter.api.Test;

class EntityDomainTest {

    private static Marga marga(String nama, String cabang) {
        return new Marga("M1", nama, "Naimarata", "Induk", cabang, "A → B");
    }

    private static Padan padan(String a, String b, String seluruh) {
        return new Padan("P1", a, b, "cakupan", seluruh, "ket");
    }

    @Test
    void jenisKelaminDariKode() {
        assertEquals(JenisKelamin.LAKI_LAKI, JenisKelamin.dariKode("l"));
        assertEquals(JenisKelamin.PEREMPUAN, JenisKelamin.dariKode(" P "));
        assertEquals("Laki-laki", JenisKelamin.LAKI_LAKI.getLabel());
        assertThrows(IllegalArgumentException.class, () -> JenisKelamin.dariKode("X"));
        assertThrows(IllegalArgumentException.class, () -> JenisKelamin.dariKode(null));
    }

    @Test
    void namaMargaFungsiBantu() {
        assertEquals("Rambe", NamaMarga.dasar("Rambe (Borbor)"));
        assertEquals("Sitorus", NamaMarga.dasar(" Sitorus "));
        assertTrue(NamaMarga.kosong(null));
        assertTrue(NamaMarga.kosong("  "));
        assertFalse(NamaMarga.kosong("a"));
        assertTrue(NamaMarga.sama(" Lubis", "lubis "));
        assertFalse(NamaMarga.sama(null, "lubis"));
        assertFalse(NamaMarga.sama("lubis", null));
        assertTrue(NamaMarga.mengandung("Tulang Naposo", " tulang"));
        assertFalse(NamaMarga.mengandung("Tulang", "amang"));
    }

    @Test
    void margaPunyaNamaDanCabang() {
        Marga m = marga("Rambe (Borbor)", "a, b,, c");
        assertEquals("Rambe", m.namaDasar());
        assertTrue(m.punyaNama("rambe"));
        assertTrue(m.punyaNama("Rambe (Borbor)"));
        assertFalse(m.punyaNama("Lubis"));
        assertFalse(m.punyaNama(" "));
        assertEquals(List.of("a", "b", "c"), m.daftarCabang());
        assertTrue(marga("Lubis", null).daftarCabang().isEmpty());
    }

    @Test
    void padanSeluruhKeturunan() {
        assertTrue(padan("A", "B", "Ya").seluruhKeturunan());
        assertTrue(padan("A", "B", " ya, semua").seluruhKeturunan());
        assertFalse(padan("A", "B", "Tidak").seluruhKeturunan());
        assertFalse(padan("A", "B", null).seluruhKeturunan());
    }

    @Test
    void padanPasanganDanKeterlibatan() {
        Padan p = padan("Lubis", "Harahap", "Ya");
        assertEquals(Optional.of("Harahap"), p.pasanganDari("lubis"));
        assertEquals(Optional.of("Lubis"), p.pasanganDari("Harahap"));
        assertEquals(Optional.empty(), p.pasanganDari("Siregar"));
        assertTrue(p.melibatkan("Lubis"));
        assertFalse(p.melibatkan("Siregar"));
    }

    @Test
    void padanMenyangkutMargaBerdasarkanNamaDasarAtauCabang() {
        Padan p = padan("Sitorus Pane", "Lubis (Batak)", "Ya");
        assertTrue(p.menyangkut("Sitorus"));
        assertTrue(p.menyangkut("Sitorus Pane"));
        assertTrue(p.menyangkut("Lubis"));
        assertFalse(p.menyangkut("Pane"));
        assertFalse(p.menyangkut("Siregar"));
        assertFalse(p.menyangkut(" "));
        assertEquals("Lubis (Batak)", p.pihakLain("Sitorus"));
        assertEquals("Sitorus Pane", p.pihakLain("Lubis"));
    }

    @Test
    void padanMenyangkutCabangDariNamaPanjang() {
        Padan p = padan("Sitorus", "Lubis", "Ya");
        assertTrue(p.menyangkut("Sitorus Pane"));
    }

    @Test
    void rumpunCocokDenganNamaAtauKurung() {
        Rumpun r = new Rumpun("R1", "Naimarata", "g", "l", "j", "m", "k");
        assertTrue(r.cocok("naimarata"));
        assertTrue(r.cocok("Guru Tatea Bulan (Naimarata)"));
        assertFalse(r.cocok("Lontung"));
        assertFalse(r.cocok(null));
    }

    @Test
    void silsilahLangkahJalurDanNamaDasar() {
        Silsilah s = new Silsilah("S1", "Rambe (Borbor)", "Borbor", "Induk", 3, "Si Raja Batak → Guru → Rambe");
        assertEquals("Rambe", s.namaDasar());
        assertEquals(List.of("Si Raja Batak", "Guru", "Rambe"), s.langkahJalur());
    }

    @Test
    void userDenganProfilDanFotoMembuatSalinan() {
        User u = new User(1, "budi", "hash", "Budi", Role.USER, null);
        User baru = u.denganProfil("Budi S", "hash2").denganFoto("foto.png");
        assertEquals("Budi S", baru.fullName());
        assertEquals("hash2", baru.passwordHash());
        assertEquals("foto.png", baru.photoPath());
        assertEquals("budi", baru.username());
        assertEquals(Role.USER, baru.role());
        assertEquals("Budi", u.fullName());
    }

    @Test
    void userToStringTidakMemuatHash() {
        User u = new User(7, "ani", "rahasia", "Ani", Role.ADMIN, null);
        assertFalse(u.toString().contains("rahasia"));
        assertTrue(u.toString().contains("ani"));
    }
}