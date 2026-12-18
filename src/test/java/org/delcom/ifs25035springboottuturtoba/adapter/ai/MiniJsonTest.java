package org.delcom.ifs25035springboottuturtoba.adapter.ai;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiniJsonTest {

    @Test
    void membacaObjekBersarang() {
        Object akar = MiniJson.baca("{\"a\": 1, \"b\": [true, false, null, \"x\"], \"c\": {\"d\": -2.5e1}}");
        assertEquals(1.0, MiniJson.ambil(akar, "a"));
        assertEquals(true, MiniJson.ambil(akar, "b", 0));
        assertEquals(false, MiniJson.ambil(akar, "b", 1));
        assertNull(MiniJson.ambil(akar, "b", 2));
        assertEquals("x", MiniJson.ambil(akar, "b", 3));
        assertEquals(-25.0, MiniJson.ambil(akar, "c", "d"));
    }

    @Test
    void membacaObjekDanLarikKosong() {
        assertEquals(Map.of(), MiniJson.baca(" { } "));
        assertEquals(List.of(), MiniJson.baca("[ ]"));
    }

    @Test
    void membacaEscapeDiDalamTeks() {
        Object hasil = MiniJson.baca("\"a\\\"b\\\\c\\/d\\n\\r\\t\\b\\f\\u0041\"");
        assertEquals("a\"b\\c/d\n\r\t\b\fA", hasil);
    }

    @Test
    void kutipMemberiEscapeDanBisaDibacaKembali() {
        String asli = "Horas \"Batak\"\n\ttab\\ \u0001 \r \b \f";
        String terkutip = MiniJson.kutip(asli);
        assertTrue(terkutip.startsWith("\"") && terkutip.endsWith("\""));
        assertTrue(terkutip.contains("\\u0001"));
        assertEquals(asli, MiniJson.baca(terkutip));
    }

    @Test
    void ambilMengembalikanNullBilaJalurTidakAda() {
        Object akar = MiniJson.baca("{\"a\":[1]}");
        assertNull(MiniJson.ambil(akar, "tidak-ada"));
        assertNull(MiniJson.ambil(akar, "a", 5));
        assertNull(MiniJson.ambil(akar, "a", -1));
        assertNull(MiniJson.ambil(akar, "a", "x"));
        assertNull(MiniJson.ambil(null, "a"));
        assertNull(MiniJson.ambil(akar, 0));
        assertEquals(akar, MiniJson.ambil(akar));
    }

    @Test
    void jsonTidakValidMelemparIllegalArgument() {
        String[] rusak = {
                "", "   ", "{", "[1,", "{\"a\"}", "{\"a\" 1}", "{a:1}", "[1 2]", "tru", "nul", "xyz",
                "\"belum ditutup", "\"\\q\"", "\"\\u12\"", "\"\\uZZZZ\"", "\"\\", "1.2.3", "[1] sisa", "-"
        };
        for (String teks : rusak) {
            assertThrows(IllegalArgumentException.class, () -> MiniJson.baca(teks));
        }
    }
}