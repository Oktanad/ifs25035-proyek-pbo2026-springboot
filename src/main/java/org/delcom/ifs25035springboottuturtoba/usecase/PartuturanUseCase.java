package org.delcom.ifs25035springboottuturtoba.usecase;

import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.ValidationException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;

/** Kamus istilah dan penentuan panggilan antara dua orang. */
public class PartuturanUseCase {

    private final IPartuturanRepository partuturanRepo;
    private final IRulePartuturanRepository ruleRepo;

    public PartuturanUseCase(IPartuturanRepository partuturanRepo, IRulePartuturanRepository ruleRepo) {
        this.partuturanRepo = partuturanRepo;
        this.ruleRepo = ruleRepo;
    }

    /** Cari nama, saring kategori Dalihan (cocok sebagian) dan jenis kelamin sasaran. */
    public List<Partuturan> kamus(String kata, String kategori, JenisKelamin gender) {
        return partuturanRepo.cari(kata).stream()
                .filter(p -> cocokKategori(p.kategoriDalihan(), kategori))
                .filter(p -> gender == null || cocokGender(p.genderTarget(), gender))
                .toList();
    }

    /** Kode kondisi yang ada pada aturan, urut dari prioritas terkecil. */
    public List<String> daftarKondisi() {
        return ruleRepo.findAllUrutPrioritas().stream()
                .map(RulePartuturan::kodeKondisi)
                .distinct()
                .toList();
    }

    /**
     * Aturan yang cocok untuk penutur dan lawan bicara. Kondisi atau usia yang null berarti belum
     * diketahui, jadi semua kemungkinan ditampilkan, urut dari prioritas terkecil.
     */
    public List<RulePartuturan> tentukan(JenisKelamin penutur, JenisKelamin lawan,
                                         String kodeKondisi, RelasiUsia usia) throws ValidationException {
        if (penutur == null || lawan == null) {
            throw new ValidationException("Pilih jenis kelamin kamu dan lawan bicara dulu");
        }
        return ruleRepo.findAllUrutPrioritas().stream()
                .filter(r -> r.genderA() == penutur && r.genderB() == lawan)
                .filter(r -> kodeKondisi == null || kodeKondisi.isBlank()
                        || r.kodeKondisi().equalsIgnoreCase(kodeKondisi))
                .filter(r -> usia == null || r.relasiUsia() == RelasiUsia.ANY || r.relasiUsia() == usia)
                .toList();
    }

    private static boolean cocokKategori(String kategoriData, String kategori) {
        if (kategori == null || kategori.isBlank()) {
            return true;
        }
        return kategoriData != null && kategoriData.contains(kategori);
    }

    private static boolean cocokGender(String target, JenisKelamin gender) {
        if (target == null) {
            return true;
        }
        String t = target.trim();
        String kode = gender == JenisKelamin.LAKI_LAKI ? "L" : "P";
        return "L/P".equals(t) || kode.equalsIgnoreCase(t);
    }
}