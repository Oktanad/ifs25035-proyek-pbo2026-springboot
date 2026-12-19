package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;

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

        private final String penanda;

        Jenis(String penanda) {
            this.penanda = penanda;
        }

        String penanda() {
            return penanda;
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

    static Map<Jenis, List<Map<String, String>>> kelompokkan(
            Map<String, List<Map<String, String>>> perFile, List<String> peringatan) {
        Map<Jenis, List<Map<String, String>>> hasil = new EnumMap<>(Jenis.class);
        Map<Jenis, String> asal = new EnumMap<>(Jenis.class);

        for (Map.Entry<String, List<Map<String, String>>> e : perFile.entrySet()) {
            String nama = e.getKey();
            List<Map<String, String>> baris = e.getValue();
            if (baris.isEmpty()) {
                peringatan.add("File " + nama + " kosong, dilewati");
            } else {
                Set<String> kolom = baris.get(0).keySet();
                Optional<Jenis> jenis = Arrays.stream(Jenis.values())
                        .filter(j -> kolom.contains(j.penanda()))
                        .findFirst();
                if (jenis.isPresent()) {
                    simpanJenis(hasil, asal, jenis.get(), nama, baris);
                } else {
                    peringatan.add("File " + nama + " tidak dikenali (kolom: " + kolom + "), diabaikan");
                }
            }
        }
        for (Jenis j : Jenis.values()) {
            if (!hasil.containsKey(j)) {
                throw new IllegalArgumentException("Tidak ada file untuk data " + j
                        + " (harus punya kolom " + j.penanda() + "). File yang dikenali: " + asal);
            }
        }
        return hasil;
    }

    private static void simpanJenis(Map<Jenis, List<Map<String, String>>> hasil, Map<Jenis, String> asal,
                                    Jenis jenis, String nama, List<Map<String, String>> baris) {
        if (hasil.containsKey(jenis)) {
            throw new IllegalArgumentException("Dua file sama-sama berisi data " + jenis + ": "
                    + asal.get(jenis) + " dan " + nama + ". Hapus salah satunya.");
        }
        hasil.put(jenis, baris);
        asal.put(jenis, nama);
    }

    private static void petakanRumpun(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> sudah = new HashSet<>();
        for (Map<String, String> b : baris) {
            Isian i = new Isian(b);
            String kode = i.wajib("id_rumpun", "rumpun");
            pastikanUnik(sudah, kode, "rumpun: id_rumpun");
            data.rumpun.add(new Rumpun(kode, i.wajib("nama_rumpun", kode),
                    i.opsional("golongan_utama"), i.opsional("leluhur_pangkal"),
                    i.opsional("jalur_silsilah_rumpun"), i.opsional("marga_induk_utama"),
                    i.opsional("keterangan_adat")));
        }
    }

    private static void petakanMarga(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> sudah = new HashSet<>();
        Set<String> namaSudah = new HashSet<>();
        for (Map<String, String> b : baris) {
            Isian i = new Isian(b);
            String kode = String.format(Locale.ROOT, "MRG_%03d", i.angka("no", "marga"));
            pastikanUnik(sudah, kode, "marga: nomor");
            String nama = i.wajib("nama_marga", kode);
            if (!namaSudah.add(nama.toLowerCase(Locale.ROOT))) {
                data.peringatan.add("marga: nama ganda \"" + nama + "\" (" + kode + ")");
            }
            String rumpun = i.wajib("rumpun_utama", kode);
            periksaRumpun(data, rumpun, "marga " + kode);
            data.marga.add(new Marga(kode, nama, rumpun, i.opsional("marga_induk"),
                    i.cabang(), i.wajib("jalur_silsilah", kode)));
        }
    }

    private static void petakanSilsilah(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> sudah = new HashSet<>();
        for (Map<String, String> b : baris) {
            Isian i = new Isian(b);
            String kode = String.format(Locale.ROOT, "SIL_%03d", i.angka("no", "silsilah"));
            pastikanUnik(sudah, kode, "silsilah: nomor");
            String rumpun = i.wajib("rumpun_utama", kode);
            periksaRumpun(data, rumpun, "silsilah " + kode);
            data.silsilah.add(new Silsilah(kode, i.wajib("nama_marga", kode), rumpun,
                    i.opsional("marga_induk"), i.angka("generasi_ke", kode),
                    i.wajib("jalur_silsilah", kode)));
        }
    }

    private static void petakanPartuturan(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> sudah = new HashSet<>();
        for (Map<String, String> b : baris) {
            Isian i = new Isian(b);
            String kode = i.wajib("id_tutur", "master_partuturan");
            pastikanUnik(sudah, kode, "master_partuturan: id_tutur");
            data.partuturan.add(new Partuturan(kode, i.wajib("nama_panggilan", kode),
                    i.opsional("kategori_dalihan"), i.opsional("gender_target"),
                    i.opsional("tingkat_generasi"), i.opsional("penjelasan_singkat")));
        }
    }

    private static void petakanRule(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> sudah = new HashSet<>();
        for (Map<String, String> b : baris) {
            Isian i = new Isian(b);
            String kode = i.wajib("id_rule", "rules_partuturan");
            pastikanUnik(sudah, kode, "rules_partuturan: id_rule");
            data.rules.add(new RulePartuturan(kode, i.angka("prioritas", kode),
                    i.wajib("kode_kondisi", kode), i.opsional("deskripsi_kondisi"),
                    JenisKelamin.dariKode(i.nilai("gender_a")),
                    JenisKelamin.dariKode(i.nilai("gender_b")),
                    relasi(i, kode),
                    i.wajib("panggilan_a_ke_b", kode), i.wajib("panggilan_b_ke_a", kode),
                    i.opsional("kategori_dalihan_b"), i.opsional("catatan_logika")));
        }
    }

    private static RelasiUsia relasi(Isian isian, String kode) {
        String teks = isian.wajib("relasi_usia_b_thd_a", kode);
        try {
            return RelasiUsia.valueOf(teks);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(kode + ": relasi_usia_b_thd_a tidak dikenal: " + teks, e);
        }
    }

    private static void petakanPadan(List<Map<String, String>> baris, DataTuturToba data) {
        Set<String> sudah = new HashSet<>();
        for (Map<String, String> b : baris) {
            Isian i = new Isian(b);
            String kode = i.wajib("id_padan", "aturan_padan");
            pastikanUnik(sudah, kode, "aturan_padan: id_padan");
            Padan p = new Padan(kode, i.wajib("marga_a", kode), i.wajib("marga_b", kode),
                    i.opsional("cakupan_padan"), i.opsional("mencakup_seluruh_keturunan"),
                    i.opsional("keterangan_sejarah_adat"));
            data.padan.add(p);
            for (String teks : List.of(p.margaA(), p.margaB())) {
                if (!dikenal(data, teks)) {
                    data.peringatan.add("padan " + kode + ": \"" + teks
                            + "\" tidak ditemukan di data marga atau rumpun");
                }
            }
        }
    }

    /**
     * Nama dari padan dianggap dikenal bila sama dengan nama marga (lengkap atau tanpa kurung),
     * diawali nama marga ("Sitorus Pane" berawal "Sitorus"), atau menyebut rumpun ("Rumpun Parna").
     */
    private static boolean dikenal(DataTuturToba data, String teks) {
        String dasar = NamaMarga.dasar(teks);
        String kecil = dasar.toLowerCase(Locale.ROOT);
        if (data.marga.stream().anyMatch(m -> cocokMarga(m, teks, dasar, kecil))) {
            return true;
        }
        return kecil.startsWith("rumpun ") && data.rumpun.stream()
                .anyMatch(r -> r.nama().toLowerCase(Locale.ROOT).contains(kecil.substring(7).trim()));
    }

    private static boolean cocokMarga(Marga m, String teks, String dasar, String kecil) {
        return m.punyaNama(teks) || m.punyaNama(dasar)
                || kecil.startsWith(m.namaDasar().toLowerCase(Locale.ROOT) + " ");
    }

    private static void periksaRumpun(DataTuturToba data, String teksRumpun, String sumber) {
        if (data.rumpun.stream().noneMatch(r -> r.cocok(teksRumpun))) {
            data.peringatan.add(sumber + ": rumpun \"" + teksRumpun + "\" tidak ada di master rumpun");
        }
    }

    private static void pastikanUnik(Set<String> sudah, String kode, String label) {
        if (!sudah.add(kode)) {
            throw new IllegalArgumentException(label + " ganda: " + kode);
        }
    }

    /** Pembungkus satu baris CSV dengan akses nilai yang aman. */
    private record Isian(Map<String, String> data) {

        String nilai(String kolom) {
            String v = data.get(kolom);
            return v == null ? "" : v.trim();
        }

        String opsional(String kolom) {
            String v = nilai(kolom);
            return v.isEmpty() ? null : v;
        }

        /** Kolom sub_marga_cabang memakai "-" untuk "tidak ada". */
        String cabang() {
            String v = opsional("sub_marga_cabang");
            return "-".equals(v) ? null : v;
        }

        String wajib(String kolom, String konteks) {
            String v = nilai(kolom);
            if (v.isEmpty()) {
                throw new IllegalArgumentException(konteks + ": kolom " + kolom + " kosong. Baris: " + data);
            }
            return v;
        }

        int angka(String kolom, String konteks) {
            try {
                return Integer.parseInt(nilai(kolom));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        konteks + ": kolom " + kolom + " bukan angka: " + data.get(kolom), e);
            }
        }
    }
}