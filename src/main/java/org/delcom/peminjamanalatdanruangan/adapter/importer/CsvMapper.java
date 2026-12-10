package org.delcom.peminjamanalatdanruangan.adapter.importer;

import org.delcom.peminjamanalatdanruangan.domain.entity.JenisKelamin;
import org.delcom.peminjamanalatdanruangan.domain.entity.Marga;
import org.delcom.peminjamanalatdanruangan.domain.entity.Padan;
import org.delcom.peminjamanalatdanruangan.domain.entity.Partuturan;
import org.delcom.peminjamanalatdanruangan.domain.entity.RelasiUsia;
import org.delcom.peminjamanalatdanruangan.domain.entity.RulePartuturan;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Mengubah baris-baris CSV menjadi entity, sekaligus memeriksa ID ganda dan rujukan yang hilang. */
public final class CsvMapper {

    private CsvMapper() {
    }

    public static DataTuturToba petakan(List<Map<String, String>> margaCsv,
                                        List<Map<String, String>> partuturanCsv,
                                        List<Map<String, String>> ruleCsv,
                                        List<Map<String, String>> padanCsv) {
        DataTuturToba data = new DataTuturToba();
        petakanMarga(margaCsv, data);
        petakanPartuturan(partuturanCsv, data);
        petakanRule(ruleCsv, data);
        petakanPadan(padanCsv, data);
        return data;
    }

    private static void petakanMarga(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> id = new HashSet<>();
        for (Map<String, String> b : baris) {
            String kode = wajib(b, "id_marga", "master_marga");
            if (!id.add(kode)) {
                throw new IllegalArgumentException("master_marga: id_marga ganda: " + kode);
            }
            data.marga.add(new Marga(kode, wajib(b, "nama_marga", kode),
                    kosongJadiNull(b.get("parent_id")),
                    angka(b, "level_hierarki", kode),
                    kosongJadiNull(b.get("golongan_besar")),
                    kosongJadiNull(b.get("rumpun_utama")),
                    kosongJadiNull(b.get("marga_induk")),
                    "ya".equalsIgnoreCase(nilai(b, "status_mandiri")),
                    kosongJadiNull(b.get("catatan_adat"))));
        }
        for (Marga m : data.marga) {
            if (m.parentId() != null && !id.contains(m.parentId())) {
                data.peringatan.add("master_marga: parent_id " + m.parentId() + " (milik " + m.idMarga() + ") tidak ada");
            }
        }
    }

    private static void petakanPartuturan(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> id = new HashSet<>();
        for (Map<String, String> b : baris) {
            String kode = wajib(b, "id_tutur", "master_partuturan");
            if (!id.add(kode)) {
                throw new IllegalArgumentException("master_partuturan: id_tutur ganda: " + kode);
            }
            data.partuturan.add(new Partuturan(kode, wajib(b, "nama_panggilan", kode),
                    kosongJadiNull(b.get("kategori_dalihan")),
                    kosongJadiNull(b.get("gender_target")),
                    kosongJadiNull(b.get("tingkat_generasi")),
                    kosongJadiNull(b.get("penjelasan_singkat"))));
        }
    }

    private static void petakanRule(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> id = new HashSet<>();
        for (Map<String, String> b : baris) {
            String kode = wajib(b, "id_rule", "rules_partuturan");
            if (!id.add(kode)) {
                throw new IllegalArgumentException("rules_partuturan: id_rule ganda: " + kode);
            }
            RelasiUsia relasi;
            try {
                relasi = RelasiUsia.valueOf(wajib(b, "relasi_usia_b_thd_a", kode));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(kode + ": relasi_usia_b_thd_a tidak dikenal: "
                        + b.get("relasi_usia_b_thd_a"));
            }
            data.rules.add(new RulePartuturan(kode, angka(b, "prioritas", kode),
                    wajib(b, "kode_kondisi", kode),
                    kosongJadiNull(b.get("deskripsi_kondisi")),
                    JenisKelamin.dariKode(nilai(b, "gender_a")),
                    JenisKelamin.dariKode(nilai(b, "gender_b")),
                    relasi,
                    wajib(b, "panggilan_a_ke_b", kode),
                    wajib(b, "panggilan_b_ke_a", kode),
                    kosongJadiNull(b.get("kategori_dalihan_b")),
                    kosongJadiNull(b.get("catatan_logika"))));
        }
    }

    private static void petakanPadan(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> id = new HashSet<>();
        for (Map<String, String> b : baris) {
            String kode = wajib(b, "id_padan", "aturan_padan");
            if (!id.add(kode)) {
                throw new IllegalArgumentException("aturan_padan: id_padan ganda: " + kode);
            }
            Padan p = new Padan(kode, wajib(b, "marga_a", kode), wajib(b, "marga_b", kode),
                    kosongJadiNull(b.get("cakupan_padan")), kosongJadiNull(b.get("keterangan_adat")));
            data.padan.add(p);
            for (String nama : new String[]{p.margaA(), p.margaB()}) {
                if (data.marga.stream().noneMatch(m -> m.punyaNama(nama))) {
                    data.peringatan.add("aturan_padan: " + kode + " menyebut marga \"" + nama
                            + "\" yang tidak ada di master_marga");
                }
            }
        }
    }

    private static String nilai(Map<String, String> baris, String kolom) {
        String v = baris.get(kolom);
        return v == null ? "" : v.trim();
    }

    /** Mengambil nilai wajib. Bila kosong, pesan error menyebut sebab dan isi barisnya. */
    private static String wajib(Map<String, String> baris, String kolom, String konteks) {
        String v = nilai(baris, kolom);
        if (v.isEmpty()) {
            String sebab = baris.containsKey(kolom)
                    ? "isinya kosong"
                    : "kolom tidak ada, kolom yang terbaca: " + baris.keySet();
            throw new IllegalArgumentException(konteks + ": kolom " + kolom + " kosong (" + sebab
                    + "). Baris: " + baris);
        }
        return v;
    }

    private static int angka(Map<String, String> baris, String kolom, String konteks) {
        try {
            return Integer.parseInt(nilai(baris, kolom));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(konteks + ": kolom " + kolom + " bukan angka: " + baris.get(kolom));
        }
    }

    private static String kosongJadiNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}