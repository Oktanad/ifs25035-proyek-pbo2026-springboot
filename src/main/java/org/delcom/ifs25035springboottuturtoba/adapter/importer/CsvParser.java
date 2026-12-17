package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import java.io.IOException;
import java.io.PushbackReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pembaca CSV sederhana (RFC 4180): mengenali tanda kutip, koma dan baris baru di dalam
 * kutip, serta BOM di awal file. Baris pertama dipakai sebagai nama kolom.
 */
final class CsvParser {

    private static final int BOM = '\uFEFF';

    private CsvParser() {
    }

    static List<Map<String, String>> baca(Reader input) throws IOException {
        PushbackReader reader = new PushbackReader(input, 1);
        Penampung penampung = new Penampung();
        boolean dalamKutip = false;

        int c = reader.read();
        if (c == BOM) {
            c = reader.read();
        }
        while (c != -1) {
            char ch = (char) c;
            dalamKutip = dalamKutip
                    ? bacaDalamKutip(reader, ch, penampung)
                    : bacaLuarKutip(reader, ch, penampung);
            c = reader.read();
        }
        penampung.selesai();
        return keBentukPeta(penampung.tabel);
    }

    /** Mengembalikan true bila kita masih berada di dalam kutip setelah karakter ini. */
    private static boolean bacaDalamKutip(PushbackReader reader, char ch, Penampung p) throws IOException {
        if (ch != '"') {
            p.sel.append(ch);
            return true;
        }
        int berikut = reader.read();
        if (berikut == '"') {
            p.sel.append('"');
            return true;
        }
        kembalikan(reader, berikut);
        return false;
    }

    /** Mengembalikan true bila karakter ini membuka kutip. */
    private static boolean bacaLuarKutip(PushbackReader reader, char ch, Penampung p) throws IOException {
        switch (ch) {
            case '"' -> {
                return true;
            }
            case ',' -> p.akhiriSel();
            case '\n' -> p.akhiriBaris();
            case '\r' -> {
                int berikut = reader.read();
                if (berikut != '\n') {
                    kembalikan(reader, berikut);
                }
                p.akhiriBaris();
            }
            default -> p.sel.append(ch);
        }
        return false;
    }

    private static void kembalikan(PushbackReader reader, int karakter) throws IOException {
        if (karakter != -1) {
            reader.unread(karakter);
        }
    }

    private static List<Map<String, String>> keBentukPeta(List<List<String>> tabel) {
        List<Map<String, String>> hasil = new ArrayList<>();
        if (tabel.isEmpty()) {
            return hasil;
        }
        List<String> judul = tabel.get(0);
        for (int i = 1; i < tabel.size(); i++) {
            List<String> nilai = tabel.get(i);
            Map<String, String> peta = new LinkedHashMap<>();
            for (int j = 0; j < judul.size(); j++) {
                peta.put(judul.get(j).trim(), j < nilai.size() ? nilai.get(j) : "");
            }
            hasil.add(peta);
        }
        return hasil;
    }

    /** Tempat sementara sel dan baris yang sedang dibaca. */
    private static final class Penampung {
        final List<List<String>> tabel = new ArrayList<>();
        final StringBuilder sel = new StringBuilder();
        private List<String> baris = new ArrayList<>();

        void akhiriSel() {
            baris.add(sel.toString());
            sel.setLength(0);
        }

        /** Baris yang seluruh selnya kosong dilewati. */
        void akhiriBaris() {
            akhiriSel();
            if (!baris.stream().allMatch(String::isBlank)) {
                tabel.add(baris);
            }
            baris = new ArrayList<>();
        }

        void selesai() {
            if (!sel.isEmpty() || !baris.isEmpty()) {
                akhiriBaris();
            }
        }
    }
}
