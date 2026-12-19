package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CsvMapperTest {

    private static Map<String, String> baris(String... pasangan) {
        Map<String, String> peta = new LinkedHashMap<>();
        for (int i = 0; i < pasangan.length; i += 2) {
            peta.put(pasangan[i], pasangan[i + 1]);
        }
        return peta;
    }

    private static List<Map<String, String>> daftar(Map<String, String> satu) {
        List<Map<String, String>> hasil = new ArrayList<>();
        hasil.add(satu);
        return hasil;
    }

    private static Map<String, String> marga(String no, String nama) {
        return baris("no", no, "nama_marga", nama, "rumpun_utama", "Naimarata", "marga_induk", nama,
                "sub_marga_cabang", "-", "jalur_silsilah", "A → B");
    }

    private static Map<String, String> padan(String a, String b) {
        return baris("id_padan", "PDN-1", "marga_a", a, "marga_b", b, "cakupan_padan", "Induk",
                "mencakup_seluruh_keturunan", "Ya", "keterangan_sejarah_adat", "ket");
    }

    private static Map<String, List<Map<String, String>>> fileLengkap() {
        Map<String, List<Map<String, String>>> semua = new LinkedHashMap<>();
        semua.put("rumpun.csv", daftar(baris("id_rumpun", "RMP-01", "nama_rumpun", "Naimarata")));
        semua.put("marga.csv", daftar(marga("1", "Limbong")));
        semua.put("silsilah.csv", daftar(baris("no", "1", "nama_marga", "Limbong", "rumpun_utama", "Naimarata",
                "marga_induk", "Limbong", "generasi_ke", "5", "jalur_silsilah", "A → B")));
        semua.put("tutur.csv", daftar(baris("id_tutur", "T1", "nama_panggilan", "Tulang",
                "kategori_dalihan", "Hula-hula", "gender_target", "L", "tingkat_generasi", "+1",
                "penjelasan_singkat", "paman")));
        semua.put("rules.csv", daftar(baris("id_rule", "R1", "prioritas", "1", "kode_kondisi", "K",
                "deskripsi_kondisi", "d", "gender_a", "L", "gender_b", "P", "relasi_usia_b_thd_a", "ANY",
                "panggilan_a_ke_b", "a", "panggilan_b_ke_a", "b", "kategori_dalihan_b", "k",
                "catatan_logika", "c")));
        semua.put("padan.csv", daftar(padan("Limbong", "Rumpun Naimarata")));
        return semua;
    }

    @Test
    void memetakanSemuaJenisTanpaPeringatan() {
        DataTuturToba data = CsvMapper.petakanSemua(fileLengkap());

        assertEquals(1, data.rumpun.size());
        assertEquals("MRG_001", data.marga.get(0).idMarga());
        assertNull(data.marga.get(0).subMargaCabang());
        assertEquals("SIL_001", data.silsilah.get(0).idSilsilah());
        assertEquals(5, data.silsilah.get(0).generasiKe());
        assertEquals("Tulang", data.partuturan.get(0).namaPanggilan());
        assertEquals(1, data.rules.size());
        assertEquals(1, data.padan.size());
        assertTrue(data.peringatan.isEmpty());
        assertTrue(data.ringkas().contains("marga=1"));
    }

    @Test
    void padanDikenalLewatAwalanNamaMarga() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.put("padan.csv", daftar(padan("Limbong Pane", "Limbong (Cabang)")));

        assertTrue(CsvMapper.petakanSemua(semua).peringatan.isEmpty());
    }

    @Test
    void padanTakDikenalMenjadiPeringatan() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.put("padan.csv", daftar(padan("Limbong", "Tidak Dikenal")));

        DataTuturToba data = CsvMapper.petakanSemua(semua);

        assertEquals(1, data.peringatan.size());
        assertTrue(data.peringatan.get(0).contains("tidak ditemukan"));
    }

    @Test
    void fileKosongDanTakDikenalMenjadiPeringatan() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.put("kosong.csv", new ArrayList<>());
        semua.put("aneh.csv", daftar(baris("x", "1")));

        assertEquals(2, CsvMapper.petakanSemua(semua).peringatan.size());
    }

    @Test
    void namaMargaGandaDanRumpunTakAdaMenjadiPeringatan() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.get("marga.csv").add(marga("2", "limbong"));
        Map<String, String> asing = marga("3", "Asing");
        asing.put("rumpun_utama", "Rumpun Hilang");
        semua.get("marga.csv").add(asing);

        DataTuturToba data = CsvMapper.petakanSemua(semua);

        assertEquals(2, data.peringatan.size());
    }

    @Test
    void cabangDiambilBilaAda() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.get("marga.csv").get(0).put("sub_marga_cabang", "Palu, Langgat");

        assertEquals("Palu, Langgat", CsvMapper.petakanSemua(semua).marga.get(0).subMargaCabang());
    }

    @Test
    void idGandaMenghentikanImpor() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.get("rumpun.csv").add(baris("id_rumpun", "RMP-01", "nama_rumpun", "Lain"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CsvMapper.petakanSemua(semua));
        assertTrue(e.getMessage().contains("ganda"));
    }

    @Test
    void jenisHilangMenghentikanImpor() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.remove("padan.csv");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CsvMapper.petakanSemua(semua));
        assertTrue(e.getMessage().contains("PADAN"));
    }

    @Test
    void duaFileDenganJenisSamaMenghentikanImpor() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.put("padan2.csv", daftar(padan("Limbong", "Limbong")));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CsvMapper.petakanSemua(semua));
        assertTrue(e.getMessage().contains("Dua file"));
    }

    @Test
    void relasiUsiaTakDikenalMenghentikanImpor() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.get("rules.csv").get(0).put("relasi_usia_b_thd_a", "ASING");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CsvMapper.petakanSemua(semua));
        assertTrue(e.getMessage().contains("relasi_usia_b_thd_a"));
    }

    @Test
    void angkaSalahMenghentikanImpor() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.get("marga.csv").get(0).put("no", "abc");

        assertThrows(IllegalArgumentException.class, () -> CsvMapper.petakanSemua(semua));
    }

    @Test
    void kolomWajibKosongMenghentikanImpor() {
        Map<String, List<Map<String, String>>> semua = fileLengkap();
        semua.get("rumpun.csv").get(0).put("nama_rumpun", " ");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> CsvMapper.petakanSemua(semua));
        assertTrue(e.getMessage().contains("nama_rumpun"));
    }
}