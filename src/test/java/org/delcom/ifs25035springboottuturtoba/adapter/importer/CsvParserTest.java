package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvParserTest {

    private static List<Map<String, String>> baca(String teks) throws IOException {
        return CsvParser.baca(new StringReader(teks));
    }

    @Test
    void membacaBarisBiasa() throws IOException {
        assertEquals(
                List.of(Map.of("a", "1", "b", "2"), Map.of("a", "3", "b", "4")),
                baca("a,b\n1,2\n3,4\n"));
    }

    @Test
    void mengenaliCrlfDanCrTunggal() throws IOException {
        assertEquals(
                List.of(Map.of("a", "1", "b", "2"), Map.of("a", "3", "b", "4")),
                baca("a,b\r\n1,2\r3,4"));
    }

    @Test
    void barisTerakhirTanpaAkhirBarisTetapDibaca() throws IOException {
        assertEquals(List.of(Map.of("a", "1")), baca("a\n1"));
    }

    @Test
    void kutipMenjagaKomaBarisBaruDanKutipGanda() throws IOException {
        List<Map<String, String>> hasil = baca("a,b\n\"x,y\",\"baris1\nbaris2\"\n\"dia bilang \"\"hai\"\"\",z\n");
        assertEquals(2, hasil.size());
        assertEquals("x,y", hasil.get(0).get("a"));
        assertEquals("baris1\nbaris2", hasil.get(0).get("b"));
        assertEquals("dia bilang \"hai\"", hasil.get(1).get("a"));
        assertEquals("z", hasil.get(1).get("b"));
    }

    @Test
    void kutipDiTengahSelDanDiAkhirFile() throws IOException {
        assertEquals("abc,de", baca("a\nab\"c,d\"e").get(0).get("a"));
        assertEquals("x", baca("a\n\"x\"").get(0).get("a"));
    }

    @Test
    void bomDiAwalFileDibuang() throws IOException {
        List<Map<String, String>> hasil = baca("\uFEFFa,b\n1,2");
        assertTrue(hasil.get(0).containsKey("a"));
        assertEquals("1", hasil.get(0).get("a"));
    }

    @Test
    void barisKosongDilewatiDanKolomKurangDiisiKosong() throws IOException {
        List<Map<String, String>> hasil = baca("a,b,c\n\n , ,\n1\n");
        assertEquals(1, hasil.size());
        assertEquals("1", hasil.get(0).get("a"));
        assertEquals("", hasil.get(0).get("b"));
        assertEquals("", hasil.get(0).get("c"));
    }

    @Test
    void namaKolomDipangkasDariSpasi() throws IOException {
        assertEquals(List.of(Map.of("a", "1", "b", "2")), baca(" a , b \n1,2\n"));
    }

    @Test
    void masukanKosongAtauHanyaJudulMenghasilkanDaftarKosong() throws IOException {
        assertTrue(baca("").isEmpty());
        assertTrue(baca("a,b\n").isEmpty());
        assertTrue(baca("\uFEFF").isEmpty());
    }
}
