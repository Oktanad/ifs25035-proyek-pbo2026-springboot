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

    private final Reader reader;
    private final List<List<String>> table = new ArrayList<>();
    private List<String> row = new ArrayList<>();
    private final StringBuilder cell = new StringBuilder();
    private boolean inQuotes = false;

    private CsvParser(Reader reader) {
        this.reader = reader;
    }

    static List<Map<String, String>> baca(Reader input) throws IOException {
        Reader reader = input.markSupported() ? input : new BufferedReader(input);
        CsvParser parser = new CsvParser(reader);
        parser.bacaSemua();
        return parser.petakan();
    }

    private void bacaSemua() throws IOException {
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
            addRow(table, row);
        }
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
        } else {
            inQuotes = false;
            if (next != -1) {
                reader.reset();
            }
        }
    }

    private void akhiriBaris(char ch) throws IOException {
        if (ch == '\r') {
            reader.mark(1);
            int next = reader.read();
            if (next != '\n' && next != -1) {
                reader.reset();
            }
        }
        akhiriSel();
        addRow(table, row);
        row = new ArrayList<>();
    }

    private void akhiriSel() {
        row.add(cell.toString());
        cell.setLength(0);
    }

    private List<Map<String, String>> petakan() {
        List<Map<String, String>> result = new ArrayList<>();
        if (table.isEmpty()) {
            return result;
        }
        List<String> header = table.get(0);
        for (int i = 1; i < table.size(); i++) {
            List<String> values = table.get(i);
            Map<String, String> map = new LinkedHashMap<>();
            for (int j = 0; j < header.size(); j++) {
                map.put(header.get(j).trim(), j < values.size() ? values.get(j) : "");
            }
            result.add(map);
        }
        return result;
    }

    /** Baris yang seluruh selnya kosong dilewati. */
    private static void addRow(List<List<String>> table, List<String> row) {
        boolean kosong = row.stream().allMatch(String::isBlank);
        if (!kosong) {
            table.add(row);
        }
    }
}
