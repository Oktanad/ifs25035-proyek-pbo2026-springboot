package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pembaca CSV sederhana: tanda kutip ganda, koma di dalam kutip, kutip ganda berulang ("") sebagai
 * satu tanda kutip, serta akhir baris LF, CRLF, atau CR. Baris kosong dilewati. Baris pertama
 * dianggap judul kolom; sel yang kurang diisi teks kosong, sel yang berlebih diabaikan.
 */
public final class CsvParser {

    private CsvParser() {
    }

    public static List<Map<String, String>> baca(Reader sumber) throws IOException {
        Pemecah pemecah = new Pemecah();
        try (BufferedReader reader = new BufferedReader(sumber)) {
            int kode = reader.read();
            while (kode != -1) {
                pemecah.terima((char) kode);
                kode = reader.read();
            }
        }
        List<List<String>> baris = pemecah.selesai();
        if (baris.isEmpty()) {
            return List.of();
        }
        List<String> judul = baris.get(0).stream().map(String::trim).toList();
        List<Map<String, String>> hasil = new ArrayList<>();
        for (List<String> sel : baris.subList(1, baris.size())) {
            hasil.add(petakan(judul, sel));
        }
        return hasil;
    }

    private static Map<String, String> petakan(List<String> judul, List<String> sel) {
        Map<String, String> peta = new LinkedHashMap<>();
        for (int i = 0; i < judul.size(); i++) {
            peta.put(judul.get(i), i < sel.size() ? sel.get(i) : "");
        }
        return peta;
    }

    /** Mesin keadaan yang memecah teks menjadi baris berisi sel. */
    private static final class Pemecah {
        private final List<List<String>> baris = new ArrayList<>();
        private final StringBuilder isi = new StringBuilder();
        private List<String> sel = new ArrayList<>();
        private boolean dalamKutip;
        private boolean kutipBaruDitutup;
        private boolean lewatiLf;

        void terima(char c) {
            if (lewatiLf) {
                lewatiLf = false;
                if (c == '\n') {
                    return;
                }
            }
            if (dalamKutip) {
                terimaDalamKutip(c);
            } else if (kutipBaruDitutup && c == '"') {
                isi.append('"');
                dalamKutip = true;
                kutipBaruDitutup = false;
            } else {
                kutipBaruDitutup = false;
                terimaBiasa(c);
            }
        }

        private void terimaDalamKutip(char c) {
            if (c == '"') {
                dalamKutip = false;
                kutipBaruDitutup = true;
            } else {
                isi.append(c);
            }
        }

        private void terimaBiasa(char c) {
            switch (c) {
                case '"' -> dalamKutip = true;
                case ',' -> akhiriSel();
                case '\r' -> {
                    akhiriBaris();
                    lewatiLf = true;
                }
                case '\n' -> akhiriBaris();
                default -> isi.append(c);
            }
        }

        private void akhiriSel() {
            sel.add(isi.toString());
            isi.setLength(0);
        }

        private void akhiriBaris() {
            akhiriSel();
            boolean kosong = sel.size() == 1 && sel.get(0).isBlank();
            if (!kosong) {
                baris.add(sel);
            }
            sel = new ArrayList<>();
        }

        List<List<String>> selesai() {
            if (isi.length() > 0 || !sel.isEmpty()) {
                akhiriBaris();
            }
            return baris;
        }
    }
}