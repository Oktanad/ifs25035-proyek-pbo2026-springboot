package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvMapperTest {

    private static Map<String, String> row(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }

    @SafeVarargs
    private static List<Map<String, String>> baris(Map<String, String>... rows) {
        return new ArrayList<>(List.of(rows));
    }

    private static Map<String, List<Map<String, String>>> lengkap() {
        Map<String, List<Map<String, String>>> f = new LinkedHashMap<>();
        f.put("rumpun.csv", baris(row("id_rumpun", "R1", "nama_rumpun", "Naimarata",
                "golongan_utama", "Guru Tatea Bulan", "leluhur_pangkal", "", "jalur_silsilah_rumpun", "",
                "marga_induk_utama", "Sitorus", "keterangan_adat", "")));
        f.put("marga.csv", baris(
                row("no", "1", "nama_marga", "Sitorus", "rumpun_utama", "Naimarata", "marga_induk", "",
                        "sub_marga_cabang", "-", "jalur_silsilah", "A → B"),
                row("no", "2", "nama_marga", "Rambe (Borbor)", "rumpun_utama", "Tak Dikenal",
                        "marga_induk", "Sitorus", "sub_marga_cabang", "Pane, Boltok", "jalur_silsilah", "A → C"),
                row("no", "3", "nama_marga", "sitorus", "rumpun_utama", "Naimarata", "marga_induk", "",
                        "sub_marga_cabang", "", "jalur_silsilah", "A → D")));
        f.put("silsilah.csv", baris(row("no", "1", "nama_marga", "Sitorus", "rumpun_utama", "Naimarata",
                "marga_induk", "", "generasi_ke", "3", "jalur_silsilah", "A → B")));
        f.put("partuturan.csv", baris(row("id_tutur", "T1", "nama_panggilan", "Tulang",
                "kategori_dalihan", "Hula-hula", "gender_target", "L", "tingkat_generasi", "-1",
                "penjelasan_singkat", "Saudara laki-laki ibu")));
        f.put("rules.csv", baris(row("id_rule", "RL1", "prioritas", "1", "kode_kondisi", "K1",
                "deskripsi_kondisi", "d", "gender_a", "L", "gender_b", "p", "relasi_usia_b_thd_a", "LEBIH_TUA",
                "panggilan_a_ke_b", "Namboru", "panggilan_b_ke_a", "Pahompu", "kategori_dalihan_b", "",
                "catatan_logika", "")));
        f.put("padan.csv", baris(
                row("id_padan", "P1", "marga_a", "Sitorus", "marga_b", "Rambe", "cakupan_padan", "",
                        "mencakup_seluruh_keturunan", "Ya", "keterangan_adat", ""),
                row("id_padan", "P2", "marga_a", "Sitorus Pane", "marga_b", "Rumpun Naimarata",
                        "cakupan_padan", "", "mencakup_seluruh_keturunan", "", "keterangan_adat", ""),
                row("id_padan", "P3", "marga_a", "Zzz", "marga_b", "Rambe (Borbor)", "cakupan_padan", "",
                        "mencakup_seluruh_keturunan", "", "keterangan_adat", "")));
        return f;
    }

    @Test
    void memetakanSemuaJenisDanMengumpulkanPeringatan() {
        DataTuturToba data = CsvMapper.petakanSemua(lengkap());

        assertEquals(1, data.rumpun.size());
        assertEquals(3, data.marga.size());
        assertEquals(1, data.silsilah.size());
        assertEquals(1, data.partuturan.size());
        assertEquals(1, data.rules.size());
        assertEquals(3, data.padan.size());

        assertEquals("MRG_001", data.marga.get(0).idMarga());
        assertNull(data.marga.get(0).subMargaCabang());
        assertNull(data.marga.get(0).margaInduk());
        assertEquals("Pane, Boltok", data.marga.get(1).subMargaCabang());
        assertNull(data.rumpun.get(0).leluhurPangkal());
        assertEquals("SIL_001", data.silsilah.get(0).idSilsilah());
        assertEquals(3, data.silsilah.get(0).generasiKe());

        RulePartuturan rule = data.rules.get(0);
        assertEquals(JenisKelamin.LAKI_LAKI, rule.genderA());
        assertEquals(JenisKelamin.PEREMPUAN, rule.genderB());
        assertEquals(RelasiUsia.LEBIH_TUA, rule.relasiUsia());
        assertEquals(1, rule.prioritas());

        assertTrue(data.peringatan.stream().anyMatch(s -> s.contains("MRG_002") && s.contains("Tak Dikenal")));
        assertTrue(data.peringatan.stream().anyMatch(s -> s.contains("nama ganda")));
        assertTrue(data.peringatan.stream().anyMatch(s -> s.contains("padan P3")));
        assertFalse(data.peringatan.stream().anyMatch(s -> s.contains("padan P1")));
        assertFalse(data.peringatan.stream().anyMatch(s -> s.contains("padan P2")));
        assertTrue(data.ringkas().contains("marga=3"));
        assertTrue(data.ringkas().contains("padan=3"));
    }

    @Test
    void fileKosongDanFileTakDikenaliHanyaMenjadiPeringatan() {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.put("aneh.csv", baris(row("foo", "bar")));
        f.put("kosong.csv", new ArrayList<>());

        DataTuturToba data = CsvMapper.petakanSemua(f);

        assertTrue(data.peringatan.stream().anyMatch(s -> s.contains("aneh.csv") && s.contains("tidak dikenali")));
        assertTrue(data.peringatan.stream().anyMatch(s -> s.contains("kosong.csv") && s.contains("kosong, dilewati")));
    }

    private static void harusGagal(Map<String, List<Map<String, String>>> f, String potongan) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> CsvMapper.petakanSemua(f));
        assertTrue(e.getMessage().contains(potongan), e.getMessage());
    }

    @Test
    void jenisYangHilangMenghentikanImpor() {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.remove("padan.csv");
        harusGagal(f, "Tidak ada file untuk data PADAN");
    }

    @Test
    void duaFileDenganJenisSamaMenghentikanImpor() {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.put("rumpun2.csv", baris(row("id_rumpun", "R9", "nama_rumpun", "Lain")));
        harusGagal(f, "Dua file sama-sama berisi data RUMPUN");
    }

    private static void duplikat(String file, String pesan) {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.get(file).add(new LinkedHashMap<>(f.get(file).get(0)));
        harusGagal(f, pesan);
    }

    @Test
    void idAtauNomorGandaMenghentikanImpor() {
        duplikat("rumpun.csv", "id_rumpun ganda");
        duplikat("marga.csv", "marga: nomor ganda");
        duplikat("silsilah.csv", "silsilah: nomor ganda");
        duplikat("partuturan.csv", "id_tutur ganda");
        duplikat("rules.csv", "id_rule ganda");
        duplikat("padan.csv", "id_padan ganda");
    }

    @Test
    void relasiUsiaYangTidakDikenalDitolak() {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.get("rules.csv").get(0).put("relasi_usia_b_thd_a", "KEMARIN");
        harusGagal(f, "tidak dikenal");
    }

    @Test
    void kodeJenisKelaminYangSalahDitolak() {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.get("rules.csv").get(0).put("gender_a", "X");
        harusGagal(f, "Kode jenis kelamin");
    }

    @Test
    void kolomAngkaYangBukanAngkaDitolak() {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.get("rules.csv").get(0).put("prioritas", "abc");
        harusGagal(f, "bukan angka");

        Map<String, List<Map<String, String>>> g = lengkap();
        g.get("marga.csv").get(0).put("no", "x");
        harusGagal(g, "bukan angka");
    }

    @Test
    void kolomWajibYangHilangAtauKosongDitolak() {
        Map<String, List<Map<String, String>>> f = lengkap();
        f.get("rumpun.csv").get(0).remove("nama_rumpun");
        harusGagal(f, "kolom tidak ada");

        Map<String, List<Map<String, String>>> g = lengkap();
        g.get("rumpun.csv").get(0).put("nama_rumpun", "   ");
        harusGagal(g, "isinya kosong");
    }
}
