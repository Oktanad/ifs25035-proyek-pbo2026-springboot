package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Locale;

/**
 * Mengenali jenis tiap CSV dari kolomnya (bukan dari nama file), lalu mengubah baris menjadi entity.
 * ID ganda dan data wajib yang kosong menghentikan impor; rujukan yang tidak ditemukan hanya jadi peringatan.
 */
public final class CsvMapper {

    /** Jenis CSV dan satu kolom yang khas untuk jenis itu. */
    public enum Jenis {
        RUMPUN("id_rumpun"),
        MARGA("sub_marga_cabang"),
        SILSILAH("generasi_ke"),
        PARTUTURAN("id_tutur"),
        RULE("id_rule"),
        PADAN("id_padan");

        final String kolomPenanda;

        Jenis(String kolomPenanda) {
            this.kolomPenanda = kolomPenanda;
        }
    }

    private CsvMapper() {
    }

    /** Kunci peta masukan = nama file, nilainya = baris hasil CsvParser. */
    public static DataTuturToba petakanSemua(Map<String, List<Map<String, String>>> perFile) {
        DataTuturToba data = new DataTuturToba();
        Map<Jenis, List<Map<String, String>>> perJenis = kelompokkan(perFile, data.peringatan);

        petakanRumpun(perJenis.get(Jenis.RUMPUN), data);
        petakanMarga(perJenis.get(Jenis.MARGA), data);
        petakanSilsilah(perJenis.get(Jenis.SILSILAH), data);
        petakanPartuturan(perJenis.get(Jenis.PARTUTURAN), data);
        petakanRule(perJenis.get(Jenis.RULE), data);
        petakanPadan(perJenis.get(Jenis.PADAN), data);
        return data;
    }

    /** Menentukan jenis tiap file dari kolomnya. Salah satu jenis hilang atau ganda: impor dihentikan. */
    private static void daftarkan(String nama, List<Map<String, String>> baris,
                                  Map<Jenis, List<Map<String, String>>> hasil, Map<Jenis, String> asal,
                                  List<String> peringatan) {
        if (baris.isEmpty()) {
            peringatan.add("File " + nama + " kosong, dilewati");
            return;
        }
        Set<String> kolom = baris.get(0).keySet();
        Jenis jenis = cariJenis(kolom);
        if (jenis == null) {
            peringatan.add("File " + nama + " tidak dikenali (kolom: " + kolom + "), diabaikan");
            return;
        }
        if (hasil.containsKey(jenis)) {
            throw new IllegalArgumentException("Dua file sama-sama berisi data " + jenis + ": "
                    + asal.get(jenis) + " dan " + nama
                    + ". Hapus salah satunya (periksa juga folder target/classes/data).");
        }
        hasil.put(jenis, baris);
        asal.put(jenis, nama);
    }

    private static Jenis cariJenis(Set<String> kolom) {
        for (Jenis j : Jenis.values()) {
            if (kolom.contains(j.kolomPenanda)) {
                return j;
            }
        }
        return null;
    }

    static Map<Jenis, List<Map<String, String>>> kelompokkan(
            Map<String, List<Map<String, String>>> perFile, List<String> peringatan) {
        Map<Jenis, List<Map<String, String>>> hasil = new EnumMap<>(Jenis.class);
        Map<Jenis, String> asal = new EnumMap<>(Jenis.class);

        for (Map.Entry<String, List<Map<String, String>>> e : perFile.entrySet()) {
            daftarkan(e.getKey(), e.getValue(), hasil, asal, peringatan);
        }

        for (Jenis j : Jenis.values()) {
            if (!hasil.containsKey(j)) {
                throw new IllegalArgumentException("Tidak ada file untuk data " + j
                        + " (harus punya kolom " + j.kolomPenanda + "). File yang dikenali: " + asal);
            }
        }
        return hasil;
    }

    private static void petakanRumpun(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> id = new HashSet<>();
        for (Map<String, String> b : baris) {
            String kode = wajib(b, "id_rumpun", "rumpun");
            if (!id.add(kode)) {
                throw new IllegalArgumentException("rumpun: id_rumpun ganda: " + kode);
            }
            data.rumpun.add(new Rumpun(kode, wajib(b, "nama_rumpun", kode),
                    kosongJadiNull(b.get("golongan_utama")),
                    kosongJadiNull(b.get("leluhur_pangkal")),
                    kosongJadiNull(b.get("jalur_silsilah_rumpun")),
                    kosongJadiNull(b.get("marga_induk_utama")),
                    kosongJadiNull(b.get("keterangan_adat"))));
        }
    }

    private static void petakanMarga(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> id = new HashSet<>();
        Set<String> nama = new HashSet<>();
        for (Map<String, String> b : baris) {
            String kode = String.format("MRG_%03d", angka(b, "no", "marga"));
            if (!id.add(kode)) {
                throw new IllegalArgumentException("marga: nomor ganda: " + b.get("no"));
            }
            String namaMarga = wajib(b, "nama_marga", kode);
            if (!nama.add(namaMarga.toLowerCase(Locale.ROOT))) {
                data.peringatan.add("marga: nama ganda \"" + namaMarga + "\" (" + kode + ")");
            }
            String rumpun = wajib(b, "rumpun_utama", kode);
            periksaRumpun(data, rumpun, "marga " + kode);
            data.marga.add(new Marga(kode, namaMarga, rumpun,
                    kosongJadiNull(b.get("marga_induk")),
                    cabangAtauNull(b.get("sub_marga_cabang")),
                    wajib(b, "jalur_silsilah", kode)));
        }
    }

    private static void petakanSilsilah(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> id = new HashSet<>();
        for (Map<String, String> b : baris) {
            String kode = String.format("SIL_%03d", angka(b, "no", "silsilah"));
            if (!id.add(kode)) {
                throw new IllegalArgumentException("silsilah: nomor ganda: " + b.get("no"));
            }
            String rumpun = wajib(b, "rumpun_utama", kode);
            periksaRumpun(data, rumpun, "silsilah " + kode);
            data.silsilah.add(new Silsilah(kode, wajib(b, "nama_marga", kode), rumpun,
                    kosongJadiNull(b.get("marga_induk")),
                    angka(b, "generasi_ke", kode),
                    wajib(b, "jalur_silsilah", kode)));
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
            } catch (IllegalArgumentException _) {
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
                    kosongJadiNull(b.get("cakupan_padan")),
                    kosongJadiNull(b.get("mencakup_seluruh_keturunan")),
                    kosongJadiNull(b.get("keterangan_sejarah_adat")));
            data.padan.add(p);
            for (String teks : new String[]{p.margaA(), p.margaB()}) {
                if (!dikenal(data, teks)) {
                    data.peringatan.add("padan " + kode + ": \"" + teks
                            + "\" tidak ditemukan di data marga atau rumpun");
                }
            }
        }
    }

    /**
     * Nama dari padan dianggap dikenal bila: sama dengan nama marga (lengkap atau tanpa kurung),
     * diawali nama marga ("Sitorus Pane" berawal "Sitorus"), atau menyebut rumpun ("Rumpun Parna").
     */
    private static boolean dikenal(DataTuturToba data, String teks) {
        String dasar = teks.contains("(") ? teks.substring(0, teks.indexOf('(')).trim() : teks.trim();
        String kecil = dasar.toLowerCase(Locale.ROOT);
        for (Marga m : data.marga) {
            if (m.punyaNama(teks) || m.punyaNama(dasar)
                    || kecil.startsWith(m.namaDasar().toLowerCase(Locale.ROOT) + " ")) {
                return true;
            }
        }
        if (kecil.startsWith("rumpun ")) {
            String sisa = kecil.substring(7).trim();
            return data.rumpun.stream().anyMatch(r -> r.nama().toLowerCase(Locale.ROOT).contains(sisa));
        }
        return false;
    }

    private static void periksaRumpun(DataTuturToba data, String teksRumpun, String sumber) {
        if (data.rumpun.stream().noneMatch(r -> r.cocok(teksRumpun))) {
            data.peringatan.add(sumber + ": rumpun \"" + teksRumpun + "\" tidak ada di master rumpun");
        }
    }

    private static String cabangAtauNull(String s) {
        String v = s == null ? "" : s.trim();
        return v.isEmpty() || v.equals("-") ? null : v;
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
                    + "). Baris: " + new LinkedHashMap<>(baris));
        }
        return v;
    }

    private static int angka(Map<String, String> baris, String kolom, String konteks) {
        try {
            return Integer.parseInt(nilai(baris, kolom));
        } catch (NumberFormatException _) {
            throw new IllegalArgumentException(konteks + ": kolom " + kolom + " bukan angka: " + baris.get(kolom));
        }
    }

    private static String kosongJadiNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}