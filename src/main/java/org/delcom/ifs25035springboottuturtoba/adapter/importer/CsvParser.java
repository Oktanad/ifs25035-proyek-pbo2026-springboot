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
        List<List<String>> table = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean inQuotes = false;
        boolean first = true;

        int c;
        while ((c = reader.read()) != -1) {
            if (first) {
                first = false;
                if (c == '\uFEFF') {
                    continue;
                }
            }
            char ch = (char) c;
            if (inQuotes) {
                if (ch == '"') {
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
                } else {
                    cell.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                row.add(cell.toString());
                cell.setLength(0);
            } else if (ch == '\n' || ch == '\r') {
                if (ch == '\r') {
                    reader.mark(1);
                    int next = reader.read();
                    if (next != '\n' && next != -1) {
                        reader.reset();
                    }
                }
                row.add(cell.toString());
                cell.setLength(0);
                addRow(table, row);
                row = new ArrayList<>();
            } else {
                cell.append(ch);
            }
        }
        if (cell.length() > 0 || !row.isEmpty()) {
            row.add(cell.toString());
            addRow(table, row);
        }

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