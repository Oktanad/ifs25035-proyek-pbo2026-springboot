package org.delcom.ifs25035springboottuturtoba.adapter.ai;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pembaca dan penulis JSON kecil, cukup untuk permintaan dan jawaban chat. Hasil baca:
 * Map, List, String, Double, Boolean, atau null.
 */
final class MiniJson {

    private final String s;
    private int i;

    private MiniJson(String s) {
        this.s = s;
    }

    static Object baca(String json) {
        MiniJson p = new MiniJson(json);
        p.lewatiSpasi();
        Object nilai = p.nilai();
        p.lewatiSpasi();
        if (p.i != p.s.length()) {
            throw p.salah("Ada sisa teks setelah JSON");
        }
        return nilai;
    }

    /** Teks dalam tanda kutip, dengan karakter khusus diberi escape. */
    static String kutip(String teks) {
        StringBuilder sb = new StringBuilder("\"");
        for (int k = 0; k < teks.length(); k++) {
            char c = teks.charAt(k);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }

    /** Mengambil nilai bersarang, mis. ambil(root, "choices", 0, "message", "content"). Tidak ada: null. */
    static Object ambil(Object akar, Object... jalur) {
        Object sekarang = akar;
        for (Object kunci : jalur) {
            sekarang = langkah(sekarang, kunci);
        }
        return sekarang;
    }

    /** Satu langkah menyusuri JSON: kunci teks untuk objek, angka untuk daftar. Salah jalan: null. */
    private static Object langkah(Object sekarang, Object kunci) {
        if (kunci instanceof String nama && sekarang instanceof Map<?, ?> peta) {
            return peta.get(nama);
        }
        if (kunci instanceof Integer urutan && sekarang instanceof List<?> daftar
                && urutan >= 0 && urutan < daftar.size()) {
            return daftar.get(urutan);
        }
        return null;
    }

    private Object nilai() {
        if (i >= s.length()) {
            throw salah("JSON berakhir terlalu cepat");
        }
        char c = s.charAt(i);
        return switch (c) {
            case '{' -> objek();
            case '[' -> larik();
            case '"' -> teks();
            case 't', 'f', 'n' -> kata();
            default -> angka();
        };
    }

    private Map<String, Object> objek() {
        Map<String, Object> hasil = new LinkedHashMap<>();
        i++;
        lewatiSpasi();
        if (ada('}')) {
            return hasil;
        }
        while (true) {
            lewatiSpasi();
            if (i >= s.length() || s.charAt(i) != '"') {
                throw salah("Kunci objek harus berupa teks");
            }
            String kunci = teks();
            lewatiSpasi();
            harus(':');
            lewatiSpasi();
            hasil.put(kunci, nilai());
            lewatiSpasi();
            if (ada(',')) {
                continue;
            }
            harus('}');
            return hasil;
        }
    }

    private List<Object> larik() {
        List<Object> hasil = new ArrayList<>();
        i++;
        lewatiSpasi();
        if (ada(']')) {
            return hasil;
        }
        while (true) {
            lewatiSpasi();
            hasil.add(nilai());
            lewatiSpasi();
            if (ada(',')) {
                continue;
            }
            harus(']');
            return hasil;
        }
    }

    private String teks() {
        StringBuilder sb = new StringBuilder();
        i++; // tanda kutip pembuka
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                tambahEscape(sb);
            } else {
                sb.append(c);
            }
        }
        throw salah("Teks tidak ditutup");
    }

    /** Membaca satu urutan escape setelah tanda garis miring terbalik dan menambahkan hasilnya. */
    private void tambahEscape(StringBuilder sb) {
        if (i >= s.length()) {
            throw salah("Teks tidak ditutup");
        }
        char e = s.charAt(i++);
        switch (e) {
            case '"', '\\', '/' -> sb.append(e);
            case 'n' -> sb.append('\n');
            case 'r' -> sb.append('\r');
            case 't' -> sb.append('\t');
            case 'b' -> sb.append('\b');
            case 'f' -> sb.append('\f');
            case 'u' -> {
                if (i + 4 > s.length()) {
                    throw salah("Escape \\u tidak lengkap");
                }
                try {
                    sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                } catch (NumberFormatException _) {
                    throw salah("Escape \\u tidak valid");
                }
                i += 4;
            }
            default -> throw salah("Escape tidak dikenal: \\" + e);
        }
    }

    private Object kata() {
        if (s.startsWith("true", i)) {
            i += 4;
            return Boolean.TRUE;
        }
        if (s.startsWith("false", i)) {
            i += 5;
            return Boolean.FALSE;
        }
        if (s.startsWith("null", i)) {
            i += 4;
            return null;
        }
        throw salah("Nilai tidak dikenal");
    }

    private Double angka() {
        int awal = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) {
            i++;
        }
        if (awal == i) {
            throw salah("Nilai tidak dikenal");
        }
        try {
            return Double.valueOf(s.substring(awal, i));
        } catch (NumberFormatException _) {
            throw salah("Angka tidak valid");
        }
    }

    private void lewatiSpasi() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
    }

    private boolean ada(char c) {
        if (i < s.length() && s.charAt(i) == c) {
            i++;
            return true;
        }
        return false;
    }

    private void harus(char c) {
        if (!ada(c)) {
            throw salah("Seharusnya ada '" + c + "'");
        }
    }

    private IllegalArgumentException salah(String pesan) {
        return new IllegalArgumentException(pesan + " (posisi " + i + ")");
    }
}