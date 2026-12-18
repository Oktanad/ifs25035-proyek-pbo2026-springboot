package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import java.io.BufferedReader;
import java.io.IOException;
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

    private CsvParser() {
    }

    static List<Map<String, String>> baca(Reader input) throws IOException {
        Reader reader = input.markSupported() ? input : new BufferedReader(input);
        return keDaftarMap(new Pembaca(reader).bacaSemua());
    }

    /** Mengubah tabel mentah menjadi daftar map; baris pertama menjadi nama kolom. */
    private static List<Map<String, String>> keDaftarMap(List<List<String>> table) {
        List<Map<String, String>> result = new ArrayList<>();
        if (table.isEmpty()) {
            return result;
        }
        List<String> header = table.get(0);
        for (int i = 1; i < table.size(); i++) {
            result.add(petakan(header, table.get(i)));
        }
        return result;
    }

    private static Map<String, String> petakan(List<String> header, List<String> values) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int j = 0; j < header.size(); j++) {
            map.put(header.get(j).trim(), j < values.size() ? values.get(j) : "");
        }
        return map;
    }

    /** Membaca karakter demi karakter sambil mengingat sel, baris, dan status tanda kutip. */
    private static final class Pembaca {
        private final Reader reader;
        private final List<List<String>> table = new ArrayList<>();
        private final StringBuilder cell = new StringBuilder();
        private List<String> row = new ArrayList<>();
        private boolean inQuotes;

        Pembaca(Reader reader) {
            this.reader = reader;
        }

        List<List<String>> bacaSemua() throws IOException {
            int c = reader.read();
            if (c == '\uFEFF') {
                c = reader.read();
            }
            while (c != -1) {
                proses((char) c);
                c = reader.read();
            }
            if (!cell.isEmpty() || !row.isEmpty()) {
                akhiriSel();
                tambahBaris();
            }
            return table;
        }

        private void proses(char ch) throws IOException {
            if (inQuotes) {
                dalamKutip(ch);
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                akhiriSel();
            } else if (ch == '\n' || ch == '\r') {
                akhiriBaris(ch);
            } else {
                cell.append(ch);
            }
        }

        private void dalamKutip(char ch) throws IOException {
            if (ch != '"') {
                cell.append(ch);
                return;
            }
            reader.mark(1);
            int next = reader.read();
            if (next == '"') {
                cell.append('"');
                return;
            }
            inQuotes = false;
            if (next != -1) {
                reader.reset();
            }
        }

        private void akhiriBaris(char ch) throws IOException {
            if (ch == '\r') {
                lewatiLf();
            }
            akhiriSel();
            tambahBaris();
        }

        /** Setelah CR, LF yang menyusul dianggap bagian dari pemisah baris yang sama. */
        private void lewatiLf() throws IOException {
            reader.mark(1);
            int next = reader.read();
            if (next != '\n' && next != -1) {
                reader.reset();
            }
        }

        private void akhiriSel() {
            row.add(cell.toString());
            cell.setLength(0);
        }

        /** Baris yang seluruh selnya kosong dilewati. */
        private void tambahBaris() {
            if (!row.stream().allMatch(String::isBlank)) {
                table.add(row);
            }
            row = new ArrayList<>();
        }
    }
}