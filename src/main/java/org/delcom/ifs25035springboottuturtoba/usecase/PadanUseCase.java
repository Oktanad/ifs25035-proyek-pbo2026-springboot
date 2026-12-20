package org.delcom.ifs25035springboottuturtoba.usecase;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.PesanChat;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.LlmException;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.service.ILlmClient;

/** Kelola data padan (tambah, ubah, hapus) dan usulan keterangan dari AI. Dipakai oleh admin. */
public class PadanUseCase {

    public static final int MAKS_NAMA = 200;
    public static final int MAKS_KETERANGAN = 1000;

    private static final Pattern ID_PADAN = Pattern.compile("PDN-(\\d{1,6})");
    private static final String PETUNJUK_AI = """
            Kamu membantu mencatat padan (janji persaudaraan) antarmarga Batak Toba. \
            Tulis satu keterangan singkat, satu atau dua kalimat berbahasa Indonesia, tentang padan dua marga \
            yang diberikan. Jangan mengarang sejarah. Kalau kamu tidak yakin, tulis keterangan netral bahwa \
            kedua marga terikat padan dan sebaiknya dipastikan kepada tetua adat. \
            Balas hanya dengan teks keterangannya.
            """;

    private final IPadanRepository repo;
    private final ILlmClient llm;

    public PadanUseCase(IPadanRepository repo, ILlmClient llm) {
        this.repo = repo;
        this.llm = llm;
    }

    public List<Padan> daftar() {
        return repo.findAll();
    }

    public Padan tambah(String margaA, String margaB, String cakupan, String seluruh, String keterangan)
            throws DomainException {
        Padan baru = bentuk(idBerikut(), margaA, margaB, cakupan, seluruh, keterangan);
        if (repo.findPasangan(baru.margaA(), baru.margaB()).isPresent()) {
            throw sudahAda(baru);
        }
        return repo.save(baru);
    }

    public Padan ubah(String id, String margaA, String margaB, String cakupan, String seluruh, String keterangan)
            throws DomainException {
        Padan padan = bentuk(id, margaA, margaB, cakupan, seluruh, keterangan);
        boolean bentrok = repo.findPasangan(padan.margaA(), padan.margaB())
                .filter(lain -> !lain.idPadan().equals(id))
                .isPresent();
        if (bentrok) {
            throw sudahAda(padan);
        }
        return repo.update(padan);
    }

    public void hapus(String id) throws EntityNotFoundException {
        repo.delete(id);
    }

    public boolean aiTersedia() {
        return llm.tersedia();
    }

    /** Meminta AI menulis usulan keterangan. Hasilnya belum disimpan; admin meninjau dulu. */
    public String usulKeterangan(String margaA, String margaB, String cakupan) throws DomainException {
        String namaA = bersih(margaA);
        String namaB = bersih(margaB);
        if (namaA.isEmpty() || namaB.isEmpty()) {
            throw new ValidationException("Isi nama kedua marga dulu sebelum membuat keterangan dengan AI");
        }
        if (!llm.tersedia()) {
            throw new LlmException("AI belum diatur. Isi OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL di file .env.");
        }
        String cakupanBersih = bersih(cakupan);
        String tanya = "Marga A: " + namaA + "\nMarga B: " + namaB
                + "\nCakupan: " + (cakupanBersih.isEmpty() ? "(belum diisi)" : cakupanBersih);
        String hasil = bersih(llm.chat(List.of(PesanChat.sistem(PETUNJUK_AI), PesanChat.pengguna(tanya))));
        if (hasil.isEmpty()) {
            throw new LlmException("AI tidak memberi jawaban. Coba lagi.");
        }
        return hasil.length() > MAKS_KETERANGAN ? hasil.substring(0, MAKS_KETERANGAN) : hasil;
    }

    private static ValidationException sudahAda(Padan padan) {
        return new ValidationException("Padan antara " + padan.margaA() + " dan " + padan.margaB() + " sudah ada");
    }

    private static Padan bentuk(String id, String margaA, String margaB, String cakupan, String seluruh,
                                String keterangan) throws ValidationException {
        String namaA = bersih(margaA);
        String namaB = bersih(margaB);
        String catatan = bersih(keterangan);
        if (namaA.isEmpty() || namaB.isEmpty()) {
            throw new ValidationException("Nama kedua marga wajib diisi");
        }
        if (namaA.length() > MAKS_NAMA || namaB.length() > MAKS_NAMA) {
            throw new ValidationException("Nama marga maksimal " + MAKS_NAMA + " karakter");
        }
        if (namaA.equalsIgnoreCase(namaB)) {
            throw new ValidationException("Marga tidak bisa berpadan dengan dirinya sendiri");
        }
        if (catatan.length() > MAKS_KETERANGAN) {
            throw new ValidationException("Keterangan maksimal " + MAKS_KETERANGAN + " karakter");
        }
        return new Padan(id, namaA, namaB, bersih(cakupan), bersih(seluruh), catatan);
    }

    /** ID baru berurutan, misalnya PDN-36 bila yang terbesar PDN-35. */
    private String idBerikut() {
        int terbesar = 0;
        for (Padan p : repo.findAll()) {
            Matcher m = ID_PADAN.matcher(p.idPadan() == null ? "" : p.idPadan());
            if (m.matches()) {
                terbesar = Math.max(terbesar, Integer.parseInt(m.group(1)));
            }
        }
        return String.format("PDN-%02d", terbesar + 1);
    }

    private static String bersih(String teks) {
        return teks == null ? "" : teks.trim();
    }
}
