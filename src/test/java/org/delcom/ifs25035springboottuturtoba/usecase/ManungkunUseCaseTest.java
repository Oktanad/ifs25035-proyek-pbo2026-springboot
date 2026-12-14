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
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.domain.service.ILlmClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ManungkunUseCaseTest {

    private ILlmClient llm;
    private IMargaRepository margaRepo;
    private IRumpunRepository rumpunRepo;
    private ISilsilahRepository silsilahRepo;
    private IPartuturanRepository partuturanRepo;
    private IRulePartuturanRepository ruleRepo;
    private IPadanRepository padanRepo;
    private ManungkunUseCase useCase;
    private List<PesanChat> dikirim;

    private static Marga marga(String nama) {
        return new Marga("M-" + nama, nama, "Rumpun A", "Induk", "Cabang", "Jalur");
    }

    @BeforeEach
    void setUp() throws Exception {
        llm = mock(ILlmClient.class);
        margaRepo = mock(IMargaRepository.class);
        rumpunRepo = mock(IRumpunRepository.class);
        silsilahRepo = mock(ISilsilahRepository.class);
        partuturanRepo = mock(IPartuturanRepository.class);
        ruleRepo = mock(IRulePartuturanRepository.class);
        padanRepo = mock(IPadanRepository.class);
        useCase = new ManungkunUseCase(llm, margaRepo, rumpunRepo, silsilahRepo,
                partuturanRepo, ruleRepo, padanRepo);

        dikirim = null;
        when(llm.chat(anyList())).thenAnswer(inv -> {
            dikirim = new ArrayList<PesanChat>(inv.getArgument(0));
            return "jawaban";
        });
    }

    @Test
    void tersediaMengikutiKlienLlm() {
        when(llm.tersedia()).thenReturn(true);
        assertTrue(useCase.tersedia());
        when(llm.tersedia()).thenReturn(false);
        assertFalse(useCase.tersedia());
    }

    @Test
    void pertanyaanKosongDitolak() {
        assertThrows(ValidationException.class, () -> useCase.tanya(null, null));
        assertThrows(ValidationException.class, () -> useCase.tanya(List.of(), "   "));
    }

    @Test
    void pertanyaanTerlaluPanjangDitolakTapiBatasnyaBoleh() throws Exception {
        String batas = "a".repeat(ManungkunUseCase.MAKS_PANJANG_PERTANYAAN);
        assertEquals("jawaban", useCase.tanya(List.of(), batas));
        assertThrows(ValidationException.class, () -> useCase.tanya(List.of(), batas + "b"));
    }

    @Test
    void tanyaTanpaRiwayatMengirimSistemLaluPengguna() throws Exception {
        assertEquals("jawaban", useCase.tanya(null, "  Apa itu pariban?  "));
        assertEquals(2, dikirim.size());
        assertEquals("system", dikirim.get(0).peran());
        assertTrue(dikirim.get(0).isi().contains("Manungkun AI"));
        assertEquals(PesanChat.pengguna("Apa itu pariban?"), dikirim.get(1));
    }

    @Test
    void riwayatDibatasiEnamPesanTerakhir() throws Exception {
        List<PesanChat> riwayat = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            riwayat.add(PesanChat.pengguna("tanya " + i));
            riwayat.add(PesanChat.asisten("jawab " + i));
        }
        useCase.tanya(riwayat, "lanjut");
        assertEquals(1 + 6 + 1, dikirim.size());
        assertEquals(riwayat.get(2), dikirim.get(1));
    }

    @Test
    void margaDariDuaPertanyaanSebelumnyaIkutDicari() throws Exception {
        when(margaRepo.findAll()).thenReturn(List.of(marga("Aaa"), marga("Bbb"), marga("Ccc")));
        List<PesanChat> riwayat = List.of(
                PesanChat.pengguna("Aaa?"), PesanChat.asisten("a"),
                PesanChat.pengguna("Bbb?"), PesanChat.asisten("b"),
                PesanChat.pengguna("Ccc?"), PesanChat.asisten("c"));
        useCase.tanya(riwayat, "dan itu?");
        String sistem = dikirim.get(0).isi();
        assertFalse(sistem.contains("- Aaa | rumpun:"));
        assertTrue(sistem.contains("- Bbb | rumpun:"));
        assertTrue(sistem.contains("- Ccc | rumpun:"));
    }

    @Test
    void bangunDataTanpaMargaDisebutTidakMemuatRincian() {
        String data = useCase.bangunData("halo");
        assertTrue(data.startsWith("DATA"));
        assertTrue(data.contains("DAFTAR NAMA MARGA"));
        assertFalse(data.contains("RINCIAN MARGA YANG DISEBUT"));
    }

    @Test
    void bangunDataMemuatSemuaBagianDanMenggantiKosongDenganStrip() {
        when(partuturanRepo.findAll()).thenReturn(List.of(
                new Partuturan("T1", "Tulang", "Hula-hula", "L", "G1", "paman"),
                new Partuturan("T2", null, " ", "P", "G1", "x")));
        when(ruleRepo.findAllUrutPrioritas()).thenReturn(List.of(
                new RulePartuturan("R1", 1, "K1", "kondisi satu", JenisKelamin.LAKI_LAKI,
                        JenisKelamin.PEREMPUAN, RelasiUsia.ANY, "Tulang", "Bere", "Hula-hula", "cat"),
                new RulePartuturan("R2", 2, null, null, null, null, RelasiUsia.ANY,
                        null, null, null, null)));
        when(rumpunRepo.findAll()).thenReturn(List.of(
                new Rumpun("RP1", "Naimarata", "Guru", "Leluhur", "Jalur", "Induk", "adat")));
        when(padanRepo.findAll()).thenReturn(List.of(
                new Padan("P1", "Lubis", "Nasution", "Seluruh", "Ya", "ket")));

        String data = useCase.bangunData("tidak ada marga");

        assertTrue(data.contains("- Tulang | Hula-hula | L | G1 | paman"));
        assertTrue(data.contains("- - | - | P | G1 | x"));
        assertTrue(data.contains("A=L, B=P"));
        assertTrue(data.contains("A=?, B=?"));
        assertTrue(data.contains("- Naimarata | Guru | Leluhur | Jalur | Induk | adat"));
        assertTrue(data.contains("- Lubis | Nasution | Seluruh | Ya | ket"));
    }

    @Test
    void bangunDataMemuatRincianMargaSilsilahDanPadan() {
        Marga siregar = marga("Siregar");
        Marga harahap = marga("Harahap");
        when(margaRepo.findAll()).thenReturn(List.of(siregar, harahap));
        when(silsilahRepo.findUntukMarga(siregar)).thenReturn(
                Optional.of(new Silsilah("S1", "Siregar", "Rumpun A", "Induk", 4, "Jalur")));
        when(padanRepo.findAll()).thenReturn(List.of(
                new Padan("P1", "Siregar", "Harahap", "Seluruh", "Ya", "ket"),
                new Padan("P2", "Lubis", "Nasution", "Seluruh", "Ya", "ket")));

        String data = useCase.bangunData("Bagaimana dengan Siregar dan Harahap?");

        assertTrue(data.contains("RINCIAN MARGA YANG DISEBUT"));
        assertTrue(data.contains("- Siregar | rumpun: Rumpun A | marga induk: Induk"
                + " | sub-marga/cabang: Cabang | jalur: Jalur | generasi ke-4"));
        assertTrue(data.contains("    padan: Siregar dengan Harahap"));
        assertTrue(data.contains("    padan: Harahap dengan Siregar"));
        assertFalse(data.contains("padan: Lubis"));
    }

    @Test
    void margaDisebutHanyaKataUtuhDanMemakaiNamaDasar() {
        Marga rambe = marga("Rambe (Borbor)");
        Marga lubis = marga("Lubis");
        List<Marga> semua = List.of(rambe, lubis);

        assertEquals(List.of(rambe), useCase.margaDisebut(semua, "Apakah RAMBE, sama?"));
        assertTrue(useCase.margaDisebut(semua, "lubisku xlubis").isEmpty());
        assertEquals(List.of(rambe, lubis), useCase.margaDisebut(semua, "lubis dan rambe"));
    }

    @Test
    void margaDisebutDibatasiDelapan() {
        List<Marga> semua = new ArrayList<>();
        StringBuilder teks = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            String nama = "Marga" + (char) ('a' + i);
            semua.add(marga(nama));
            teks.append(nama).append(' ');
        }
        assertEquals(8, useCase.margaDisebut(semua, teks.toString()).size());
    }
}
