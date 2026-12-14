package org.delcom.ifs25035springboottuturtoba.domain.entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityTest {

    private static Marga marga(String nama, String cabang) {
        return new Marga("MRG_001", nama, "Naimarata", "Induk", cabang, "Si Raja Batak → Guru → " + nama);
    }

    @Test
    void margaNamaDasarMembuangKeteranganKurung() {
        assertEquals("Rambe", marga("Rambe (Borbor)", null).namaDasar());
        assertEquals("Siregar", marga("Siregar", null).namaDasar());
        assertEquals("(Aneh)", marga("(Aneh)", null).namaDasar());
    }

    @Test
    void margaPunyaNamaMencocokkanNamaLengkapAtauDasar() {
        Marga m = marga("Rambe (Borbor)", null);
        assertTrue(m.punyaNama("rambe"));
        assertTrue(m.punyaNama("  RAMBE (borbor) "));
        assertFalse(m.punyaNama("Siregar"));
        assertFalse(m.punyaNama(null));
        assertFalse(m.punyaNama("  "));
    }

    @Test
    void margaDaftarCabangDipecahDanDibersihkan() {
        assertEquals(List.of("Hutauruk", "Hutagalung"), marga("Siregar", "Hutauruk, Hutagalung, ,").daftarCabang());
        assertTrue(marga("Siregar", null).daftarCabang().isEmpty());
    }

    @Test
    void silsilahNamaDasarDanLangkahJalur() {
        Silsilah s = new Silsilah("SIL_001", "Rambe (Borbor)", "Borbor", "Borbor", 3,
                "Si Raja Batak → Guru Tatea Bulan →  → Rambe");
        assertEquals("Rambe", s.namaDasar());
        assertEquals(List.of("Si Raja Batak", "Guru Tatea Bulan", "Rambe"), s.langkahJalur());
        assertEquals("Siregar", new Silsilah("S", "Siregar", "R", "I", 1, "x").namaDasar());
    }

    @Test
    void rumpunCocokDenganNamaAtauTeksBerkurung() {
        Rumpun r = new Rumpun("RMP_01", "Naimarata", "Lontung", "Guru", "jalur", "Induk", "adat");
        assertTrue(r.cocok("naimarata"));
        assertTrue(r.cocok("Guru Tatea Bulan (Naimarata)"));
        assertFalse(r.cocok("Lontung"));
        assertFalse(r.cocok(null));
        assertFalse(r.cocok(" "));
    }

    @Test
    void jenisKelaminDariKode() {
        assertEquals(JenisKelamin.LAKI_LAKI, JenisKelamin.dariKode(" l "));
        assertEquals(JenisKelamin.PEREMPUAN, JenisKelamin.dariKode("P"));
        assertEquals("Laki-laki", JenisKelamin.LAKI_LAKI.getLabel());
        assertEquals("Perempuan", JenisKelamin.PEREMPUAN.getLabel());
        assertThrows(IllegalArgumentException.class, () -> JenisKelamin.dariKode("X"));
        assertThrows(IllegalArgumentException.class, () -> JenisKelamin.dariKode(null));
    }

    @Test
    void pesanChatPembantuDanPeran() {
        assertEquals("system", PesanChat.sistem("a").peran());
        assertEquals("assistant", PesanChat.asisten("b").peran());
        assertTrue(PesanChat.pengguna("c").dariPengguna());
        assertFalse(PesanChat.asisten("d").dariPengguna());
        assertEquals("c", PesanChat.pengguna("c").isi());
    }
}