package org.delcom.peminjamanalatdanruangan.usecase;

import org.delcom.peminjamanalatdanruangan.domain.entity.JenisKelamin;
import org.delcom.peminjamanalatdanruangan.domain.entity.Partuturan;
import org.delcom.peminjamanalatdanruangan.domain.entity.RelasiUsia;
import org.delcom.peminjamanalatdanruangan.domain.entity.RulePartuturan;
import org.delcom.peminjamanalatdanruangan.domain.exception.ValidationException;
import org.delcom.peminjamanalatdanruangan.domain.repository.IPartuturanRepository;
import org.delcom.peminjamanalatdanruangan.domain.repository.IRulePartuturanRepository;

import java.util.List;

public class PartuturanUseCase {

    private final IPartuturanRepository partuturanRepo;
    private final IRulePartuturanRepository ruleRepo;

    public PartuturanUseCase(IPartuturanRepository partuturanRepo, IRulePartuturanRepository ruleRepo) {
        this.partuturanRepo = partuturanRepo;
        this.ruleRepo = ruleRepo;
    }

    /** Kamus: cari nama, saring kategori Dalihan (cocok sebagian) dan jenis kelamin sasaran. */
    public List<Partuturan> kamus(String kata, String kategori, JenisKelamin gender) {
        return partuturanRepo.cari(kata).stream()
                .filter(p -> kategori == null || kategori.isBlank()
                        || (p.kategoriDalihan() != null && p.kategoriDalihan().contains(kategori)))
                .filter(p -> gender == null || cocokGender(p.genderTarget(), gender))
                .toList();
    }

    private static boolean cocokGender(String target, JenisKelamin gender) {
        if (target == null) {
            return true;
        }
        String t = target.trim();
        return t.equals("L/P") || t.equalsIgnoreCase(gender == JenisKelamin.LAKI_LAKI ? "L" : "P");
    }

    /** Kode kondisi yang ada pada aturan, urut dari prioritas terkecil. */
    public List<String> daftarKondisi() {
        return ruleRepo.findAllUrutPrioritas().stream()
                .map(RulePartuturan::kodeKondisi)
                .distinct()
                .toList();
    }

    /**
     * Aturan yang cocok untuk A (penutur) dan B (lawan bicara). Kondisi atau usia yang null
     * berarti belum diketahui, jadi semua kemungkinan ditampilkan, urut dari prioritas terkecil.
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
}