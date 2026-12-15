package org.delcom.ifs25035springboottuturtoba.usecase;

import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.PesanChat;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.exception.LlmException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.domain.service.ILlmClient;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManungkunUseCaseTest {

    // ---------- Data contoh ----------

    private static final Marga SITORUS = new Marga("m1", "Sitorus", "Naimarata", "Sitorus", "Pane, Boltok", "Si Raja Batak");
    private static final Marga RAMBE = new Marga("m2", "Rambe (Borbor)", "Borbor", null, " ", null);

    private static final List<Marga> MARGA = List.of(SITORUS, RAMBE);
    private static final List<Silsilah> SILSILAH =
            List.of(new Silsilah("s1", "Sitorus", "Naimarata", "Sitorus", 3, "Si Raja Batak → Sitorus"));
    private static final List<Partuturan> PARTUTURAN = List.of(
            new Partuturan("t1", "Tulang", "Hula-hula", "L", "-1", "Saudara laki-laki ibu"),
            new Partuturan("t2", "Anonim", null, " ", null, null));
    private static final List<RulePartuturan> RULE = List.of(
            new RulePartuturan("r2", 2, "K2", "Kondisi dua", null, null, RelasiUsia.ANY, null, "", null, null),
            new RulePartuturan("r1", 1, "K1", "Kondisi satu", JenisKelamin.LAKI_LAKI, JenisKelamin.PEREMPUAN,
                    RelasiUsia.LEBIH_TUA, "Namboru", "Pahompu", "Boru", "Catatan satu"));
    private static final List<Rumpun> RUMPUN =
            List.of(new Rumpun("u1", "Naimarata", "Guru Tatea Bulan", "Si Raja Batak", "jalur", "Sitorus", "Keterangan"));
    private static final List<Padan> PADAN = List.of(
            new Padan("p1", "Sitorus", "Rambe", "Ya", "Ya", "Padan lama"),
            new Padan("p2", "Lain", "Beda", null, null, null));

    // ---------- Pengganti klien AI dan repository ----------

    private static final class LlmPalsu implements ILlmClient {
        boolean siap = true;
        String jawaban = "Horas, ini jawabannya.";
        LlmException galat;
        List<PesanChat> diterima;

        @Override
        public boolean tersedia() {
            return siap;
        }

        @Override
        public String chat(List<PesanChat> pesan) throws LlmException {
            diterima = pesan;
            if (galat != null) {
                throw galat;
            }
            return jawaban;
        }
    }

    private static final class MargaRepo implements IMargaRepository {
        final List<Marga> data;

        MargaRepo(List<Marga> data) {
            this.data = data;
        }

        public List<Marga> findAll() {
            return data;
        }

        public Marga findById(String id) {
            return null;
        }

        public Marga update(Marga m) {
            return m;
        }

        public void delete(String id) {
            // tidak dipakai dalam tes ini
        }

        public Marga save(Marga m) {
            return m;
        }
    }

    private static final class RumpunRepo implements IRumpunRepository {
        public List<Rumpun> findAll() {
            return RUMPUN;
        }

        public Rumpun findById(String id) {
            return null;
        }

        public Rumpun update(Rumpun r) {
            return r;
        }

        public void delete(String id) {
            // tidak dipakai dalam tes ini
        }

        public Rumpun save(Rumpun r) {
            return r;
        }
    }

    private static final class SilsilahRepo implements ISilsilahRepository {
        public List<Silsilah> findAll() {
            return SILSILAH;
        }

        public Silsilah findById(String id) {
            return null;
        }

        public Silsilah update(Silsilah s) {
            return s;
        }

        public void delete(String id) {
            // tidak dipakai dalam tes ini
        }

        public Silsilah save(Silsilah s) {
            return s;
        }
    }

    private static final class PartuturanRepo implements IPartuturanRepository {
        public List<Partuturan> findAll() {
            return PARTUTURAN;
        }

        public Partuturan findById(String id) {
            return null;
        }

        public Partuturan update(Partuturan p) {
            return p;
        }

        public void delete(String id) {
            // tidak dipakai dalam tes ini
        }

        public Partuturan save(Partuturan p) {
            return p;
        }
    }

    private static final class RuleRepo implements IRulePartuturanRepository {
        public List<RulePartuturan> findAll() {
            return RULE;
        }

        public RulePartuturan findById(String id) {
            return null;
        }

        public RulePartuturan update(RulePartuturan r) {
            return r;
        }

        public void delete(String id) {
            // tidak dipakai dalam tes ini
        }

        public RulePartuturan save(RulePartuturan r) {
            return r;
        }
    }

    private static final class PadanRepo implements IPadanRepository {
        public List<Padan> findAll() {
            return PADAN;
        }

        public Padan findById(String id) {
            return null;
        }

        public Padan update(Padan p) {
            return p;
        }

        public void delete(String id) {
            // tidak dipakai dalam tes ini
        }

        public Padan save(Padan p) {
            return p;
        }
    }

    private static ManungkunUseCase buat(LlmPalsu llm, List<Marga> marga) {
        return new ManungkunUseCase(llm, new MargaRepo(marga), new RumpunRepo(), new SilsilahRepo(),
                new PartuturanRepo(), new RuleRepo(), new PadanRepo());
    }

    private static ManungkunUseCase buat(LlmPalsu llm) {
        return buat(llm, MARGA);
    }

    // ---------- Tes ----------

    @Test
    void tersediaMengikutiKlienAi() {
        LlmPalsu llm = new LlmPalsu();
        assertTrue(buat(llm).tersedia());
        llm.siap = false;
        assertFalse(buat(llm).tersedia());
    }

    @Test
    void pertanyaanKosongAtauNullDitolak() {
        ManungkunUseCase uc = buat(new LlmPalsu());
        assertThrows(ValidationException.class, () -> uc.tanya(List.of(), null));
        assertThrows(ValidationException.class, () -> uc.tanya(List.of(), "   "));
    }

    @Test
    void pertanyaanTerlaluPanjangDitolak() throws Exception {
        ManungkunUseCase uc = buat(new LlmPalsu());
        String panjang = "a".repeat(ManungkunUseCase.MAKS_PANJANG_PERTANYAAN + 1);
        ValidationException e = assertThrows(ValidationException.class, () -> uc.tanya(List.of(), panjang));
        assertTrue(e.getMessage().contains("terlalu panjang"));
        // tepat di batas masih boleh
        assertDoesNotThrowTanya(uc, "a".repeat(ManungkunUseCase.MAKS_PANJANG_PERTANYAAN));
    }

    private static void assertDoesNotThrowTanya(ManungkunUseCase uc, String tanya) throws Exception {
        assertEquals("Horas, ini jawabannya.", uc.tanya(null, tanya));
    }

    @Test
    void mengirimDataSebagaiPesanSistemLaluPertanyaan() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        String jawab = buat(llm).tanya(null, "  Apa arti Tulang?  ");

        assertEquals("Horas, ini jawabannya.", jawab);
        assertEquals(2, llm.diterima.size());
        PesanChat sistem = llm.diterima.get(0);
        assertEquals("system", sistem.peran());
        assertTrue(sistem.isi().contains("Manungkun AI"));
        assertTrue(sistem.isi().contains("KAMUS PARTUTURAN"));
        assertTrue(sistem.isi().contains("- Tulang | Hula-hula | L | -1 | Saudara laki-laki ibu"));
        assertTrue(sistem.isi().contains("- Anonim | - | - | - | -"));
        assertTrue(sistem.isi().contains("RUMPUN"));
        assertTrue(sistem.isi().contains("- Naimarata | Guru Tatea Bulan"));
        assertTrue(sistem.isi().contains("PADAN"));
        assertTrue(sistem.isi().contains("- Sitorus | Rambe | Ya | Ya | Padan lama"));
        assertTrue(sistem.isi().contains("DAFTAR NAMA MARGA YANG ADA DI DATA"));
        assertTrue(sistem.isi().contains("Sitorus, Rambe (Borbor)"));
        assertFalse(sistem.isi().contains("RINCIAN MARGA YANG DISEBUT"));

        PesanChat terakhir = llm.diterima.get(1);
        assertEquals("user", terakhir.peran());
        assertEquals("Apa arti Tulang?", terakhir.isi());
    }

    @Test
    void aturanPanggilanDiurutkanDariPrioritasKecil() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        buat(llm).tanya(List.of(), "Panggilan apa?");
        String data = llm.diterima.get(0).isi();

        int satu = data.indexOf("- prioritas 1 | K1 (Kondisi satu) | A=L, B=P | usia B terhadap A: LEBIH_TUA"
                + " | A memanggil B: Namboru | B memanggil A: Pahompu | B adalah Boru | catatan: Catatan satu");
        int dua = data.indexOf("- prioritas 2 | K2 (Kondisi dua) | A=?, B=? | usia B terhadap A: ANY"
                + " | A memanggil B: - | B memanggil A: - | B adalah - | catatan: -");
        assertTrue(satu >= 0, "aturan prioritas 1 tidak ditemukan");
        assertTrue(dua > satu, "aturan prioritas 2 harus setelah prioritas 1");
    }

    @Test
    void margaYangDisebutDiberiRincianLengkap() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        buat(llm).tanya(List.of(), "Apa padan marga sitorus?");
        String data = llm.diterima.get(0).isi();

        assertTrue(data.contains("RINCIAN MARGA YANG DISEBUT"));
        assertTrue(data.contains("- Sitorus | rumpun: Naimarata | marga induk: Sitorus"
                + " | sub-marga/cabang: Pane, Boltok | jalur: Si Raja Batak | generasi ke-3"));
        assertTrue(data.contains("    padan: Sitorus dengan Rambe"));
        assertFalse(data.contains("padan: Sitorus dengan Beda"));
        // Rambe tidak disebut, jadi tidak punya rincian
        assertFalse(data.contains("- Rambe (Borbor) | rumpun"));
    }

    @Test
    void margaTanpaSilsilahDanDenganKurungTetapDirinci() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        buat(llm).tanya(List.of(), "Ceritakan Rambe");
        String data = llm.diterima.get(0).isi();

        assertTrue(data.contains("- Rambe (Borbor) | rumpun: Borbor | marga induk: - | sub-marga/cabang: -"
                + " | jalur: -\n"));
        assertFalse(data.contains("generasi ke-"));
        assertTrue(data.contains("    padan: Rambe dengan Sitorus"));
    }

    @Test
    void namaMargaHarusKataUtuh() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        buat(llm).tanya(List.of(), "Apakah Sitorusan itu marga?");
        assertFalse(llm.diterima.get(0).isi().contains("RINCIAN MARGA YANG DISEBUT"));
    }

    @Test
    void margaDariDuaPertanyaanSebelumnyaIkutDicari() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        List<PesanChat> riwayat = List.of(
                PesanChat.pengguna("Apa padan Sitorus?"), PesanChat.asisten("Padannya Rambe."));
        buat(llm).tanya(riwayat, "Kalau yang satunya?");

        assertTrue(llm.diterima.get(0).isi().contains("RINCIAN MARGA YANG DISEBUT"));
        assertEquals(4, llm.diterima.size());
        assertEquals("assistant", llm.diterima.get(2).peran());
    }

    @Test
    void margaDariPertanyaanLebihLamaTidakDicari() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        List<PesanChat> riwayat = List.of(
                PesanChat.pengguna("Apa padan Sitorus?"), PesanChat.asisten("Padannya Rambe."),
                PesanChat.pengguna("Siapa itu tulang?"), PesanChat.asisten("Saudara ibu."),
                PesanChat.pengguna("Dan namboru?"), PesanChat.asisten("Saudara perempuan ayah."));
        buat(llm).tanya(riwayat, "Terima kasih");

        // Sitorus ada di pertanyaan paling lama (ketiga dari belakang), jadi tidak dipakai mencari
        assertFalse(llm.diterima.get(0).isi().contains("RINCIAN MARGA YANG DISEBUT"));
    }

    @Test
    void riwayatDipangkasMenjadiEnamPesanTerakhir() throws Exception {
        LlmPalsu llm = new LlmPalsu();
        List<PesanChat> riwayat = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            riwayat.add(i % 2 == 1 ? PesanChat.pengguna("tanya " + i) : PesanChat.asisten("jawab " + i));
        }
        buat(llm).tanya(riwayat, "tanya 11");

        // 1 pesan sistem + 6 riwayat + 1 pertanyaan baru
        assertEquals(8, llm.diterima.size());
        assertEquals("tanya 5", llm.diterima.get(1).isi());
        assertEquals("jawab 10", llm.diterima.get(6).isi());
        assertEquals("tanya 11", llm.diterima.get(7).isi());
    }

    @Test
    void rincianMargaDibatasiDelapan() throws Exception {
        List<Marga> banyak = new ArrayList<>();
        StringBuilder tanya = new StringBuilder("Bandingkan");
        for (int i = 0; i < 10; i++) {
            String nama = "Marga" + (char) ('a' + i);
            banyak.add(new Marga("x" + i, nama, "Rumpun", nama, null, null));
            tanya.append(' ').append(nama);
        }
        LlmPalsu llm = new LlmPalsu();
        buat(llm, banyak).tanya(List.of(), tanya.toString());
        String data = llm.diterima.get(0).isi();

        int jumlah = data.split("\\| rumpun: ", -1).length - 1;
        assertEquals(8, jumlah);
        assertTrue(data.contains("- Margah | rumpun"));
        assertFalse(data.contains("- Margai | rumpun"));
    }

    @Test
    void margaDisebutTidakMenggandakanNamaYangSama() {
        ManungkunUseCase uc = buat(new LlmPalsu());
        List<Marga> kembar = List.of(SITORUS, SITORUS);
        assertEquals(1, uc.margaDisebut(kembar, "sitorus sitorus").size());
    }

    @Test
    void galatDariKlienAiDiteruskan() {
        LlmPalsu llm = new LlmPalsu();
        llm.galat = new LlmException("Layanan AI menolak");
        LlmException e = assertThrows(LlmException.class, () -> buat(llm).tanya(List.of(), "Halo"));
        assertEquals("Layanan AI menolak", e.getMessage());
    }
}