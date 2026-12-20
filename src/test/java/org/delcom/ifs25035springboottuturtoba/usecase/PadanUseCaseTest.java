package org.delcom.ifs25035springboottuturtoba.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.PesanChat;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.LlmException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.service.ILlmClient;
import org.junit.jupiter.api.Test;

class PadanUseCaseTest {

    private static final class RepoPadan implements IPadanRepository {
        final List<Padan> data = new ArrayList<>();

        @Override
        public List<Padan> findAll() {
            return List.copyOf(data);
        }

        @Override
        public Padan findById(String id) throws EntityNotFoundException {
            return data.stream().filter(p -> id.equals(p.idPadan())).findFirst()
                    .orElseThrow(() -> new EntityNotFoundException("tidak ada " + id));
        }

        @Override
        public Padan save(Padan padan) {
            data.add(padan);
            return padan;
        }

        @Override
        public Padan update(Padan padan) throws EntityNotFoundException {
            data.remove(findById(padan.idPadan()));
            data.add(padan);
            return padan;
        }

        @Override
        public void delete(String id) throws EntityNotFoundException {
            data.remove(findById(id));
        }
    }

    private static final class LlmPalsu implements ILlmClient {
        boolean siap = true;
        String jawaban = "Padan ini mengikat kedua marga.";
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

    private final RepoPadan repo = new RepoPadan();
    private final LlmPalsu llm = new LlmPalsu();
    private final PadanUseCase useCase = new PadanUseCase(repo, llm);

    private static Padan padan(String id, String a, String b) {
        return new Padan(id, a, b, "Marga Induk", "Ya", "ket");
    }

    @Test
    void tambahPertamaMendapatIdPdn01DanMembersihkanSpasi() throws DomainException {
        Padan hasil = useCase.tambah("  Sitorus ", " Rambe", " Marga Induk ", " Ya ", " Catatan ");

        assertEquals("PDN-01", hasil.idPadan());
        assertEquals("Sitorus", hasil.margaA());
        assertEquals("Rambe", hasil.margaB());
        assertEquals("Marga Induk", hasil.cakupan());
        assertEquals("Ya", hasil.mencakupSeluruh());
        assertEquals("Catatan", hasil.keterangan());
        assertEquals(1, useCase.daftar().size());
    }

    @Test
    void idBerikutMelanjutkanNomorTerbesarDanMengabaikanIdLain() throws DomainException {
        repo.data.add(padan("PDN-05", "A", "B"));
        repo.data.add(padan("XYZ", "C", "D"));
        repo.data.add(padan(null, "E", "F"));

        assertEquals("PDN-06", useCase.tambah("G", "H", null, null, null).idPadan());
    }

    @Test
    void tambahMenyimpanNullSebagaiTeksKosong() throws DomainException {
        Padan hasil = useCase.tambah("G", "H", null, null, null);

        assertEquals("", hasil.cakupan());
        assertEquals("", hasil.mencakupSeluruh());
        assertEquals("", hasil.keterangan());
    }

    @Test
    void tambahMenolakNamaKosong() {
        assertThrows(ValidationException.class, () -> useCase.tambah(" ", "B", "", "", ""));
        assertThrows(ValidationException.class, () -> useCase.tambah("A", null, "", "", ""));
    }

    @Test
    void tambahMenolakNamaTerlaluPanjang() {
        String panjang = "x".repeat(PadanUseCase.MAKS_NAMA + 1);

        assertThrows(ValidationException.class, () -> useCase.tambah(panjang, "B", "", "", ""));
        assertThrows(ValidationException.class, () -> useCase.tambah("A", panjang, "", "", ""));
    }

    @Test
    void tambahMenolakMargaYangSama() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> useCase.tambah("Sitorus", " sitorus ", "", "", ""));

        assertTrue(e.getMessage().contains("dirinya sendiri"));
    }

    @Test
    void tambahMenolakKeteranganTerlaluPanjang() {
        String panjang = "k".repeat(PadanUseCase.MAKS_KETERANGAN + 1);

        assertThrows(ValidationException.class, () -> useCase.tambah("A", "B", "", "", panjang));
    }

    @Test
    void tambahMenolakPasanganGandaMeskipUrutanTerbalik() throws DomainException {
        useCase.tambah("Sitorus", "Rambe", "", "", "");

        ValidationException e = assertThrows(ValidationException.class,
                () -> useCase.tambah("Rambe", "Sitorus", "", "", ""));

        assertTrue(e.getMessage().contains("sudah ada"));
        assertEquals(1, repo.data.size());
    }

    @Test
    void ubahMenggantiDataPadan() throws DomainException {
        repo.data.add(padan("PDN-01", "A", "B"));

        Padan hasil = useCase.ubah("PDN-01", "A", "B", "Cabang", "Tidak", "Baru");

        assertEquals("Cabang", hasil.cakupan());
        assertEquals("Baru", repo.findById("PDN-01").keterangan());
    }

    @Test
    void ubahBolehMemakaiPasanganMilikSendiri() throws DomainException {
        repo.data.add(padan("PDN-01", "A", "B"));

        assertEquals("Baru", useCase.ubah("PDN-01", "A", "B", "", "", "Baru").keterangan());
    }

    @Test
    void ubahMenolakPasanganMilikPadanLain() {
        repo.data.add(padan("PDN-01", "A", "B"));
        repo.data.add(padan("PDN-02", "C", "D"));

        assertThrows(ValidationException.class, () -> useCase.ubah("PDN-02", "B", "A", "", "", ""));
    }

    @Test
    void ubahDataTakAdaMelemparEntityNotFound() {
        assertThrows(EntityNotFoundException.class, () -> useCase.ubah("PDN-99", "A", "B", "", "", ""));
    }

    @Test
    void ubahMenolakDataTidakValid() {
        assertThrows(ValidationException.class, () -> useCase.ubah("PDN-01", "", "B", "", "", ""));
    }

    @Test
    void hapusMenghilangkanDataDanGagalBilaTakAda() throws DomainException {
        repo.data.add(padan("PDN-01", "A", "B"));

        useCase.hapus("PDN-01");

        assertTrue(useCase.daftar().isEmpty());
        assertThrows(EntityNotFoundException.class, () -> useCase.hapus("PDN-01"));
    }

    @Test
    void aiTersediaMengikutiKlien() {
        assertTrue(useCase.aiTersedia());
        llm.siap = false;
        assertFalse(useCase.aiTersedia());
    }

    @Test
    void usulKeteranganMengirimDuaPesanDanMembersihkanHasil() throws DomainException {
        llm.jawaban = "  Hasil AI.  ";

        String hasil = useCase.usulKeterangan(" Sitorus ", "Rambe", "Marga Induk");

        assertEquals("Hasil AI.", hasil);
        assertEquals(2, llm.diterima.size());
        assertEquals("system", llm.diterima.get(0).peran());
        assertTrue(llm.diterima.get(1).isi().contains("Marga A: Sitorus"));
        assertTrue(llm.diterima.get(1).isi().contains("Cakupan: Marga Induk"));
    }

    @Test
    void usulKeteranganMenandaiCakupanYangBelumDiisi() throws DomainException {
        useCase.usulKeterangan("A", "B", null);

        assertTrue(llm.diterima.get(1).isi().contains("(belum diisi)"));
    }

    @Test
    void usulKeteranganMemotongHasilYangTerlaluPanjang() throws DomainException {
        llm.jawaban = "a".repeat(PadanUseCase.MAKS_KETERANGAN + 50);

        assertEquals(PadanUseCase.MAKS_KETERANGAN, useCase.usulKeterangan("A", "B", "").length());
    }

    @Test
    void usulKeteranganMenolakNamaKosong() {
        assertThrows(ValidationException.class, () -> useCase.usulKeterangan("", "B", ""));
        assertThrows(ValidationException.class, () -> useCase.usulKeterangan("A", null, ""));
    }

    @Test
    void usulKeteranganGagalBilaAiBelumDiatur() {
        llm.siap = false;

        assertThrows(LlmException.class, () -> useCase.usulKeterangan("A", "B", ""));
    }

    @Test
    void usulKeteranganGagalBilaJawabanKosong() {
        llm.jawaban = "   ";

        assertThrows(LlmException.class, () -> useCase.usulKeterangan("A", "B", ""));
    }

    @Test
    void usulKeteranganMeneruskanKegagalanAi() {
        llm.galat = new LlmException("Kunci API ditolak");

        LlmException e = assertThrows(LlmException.class, () -> useCase.usulKeterangan("A", "B", ""));

        assertEquals("Kunci API ditolak", e.getMessage());
    }
}
