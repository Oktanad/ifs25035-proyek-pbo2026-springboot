package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CsvParserTest {

    private static List<Map<String, String>> baca(String teks) throws IOException {
        return CsvParser.baca(new StringReader(teks));
    }

    @Test
    void barisDanKolomDasar() throws IOException {
        assertEquals(List.of(Map.of("a", "1", "b", "2")), baca("a,b\n1,2\n"));
    }

    @Test
    void kutipKomaDanKutipGanda() throws IOException {
        List<Map<String, String>> hasil = baca("a,b\n\"x,y\",\"dia bilang \"\"hai\"\"\"\n");
        assertEquals("x,y", hasil.get(0).get("a"));
        assertEquals("dia bilang \"hai\"", hasil.get(0).get("b"));
    }

    @Test
    void kutipBisaMemuatBarisBaru() throws IOException {
        assertEquals("satu\ndua", baca("a,b\n\"satu\ndua\",z\n").get(0).get("a"));
    }

    @Test
    void akhirBarisCrlfDanCr() throws IOException {
        assertEquals(2, baca("a,b\r\n1,2\r\n3,4\r\n").size());
        assertEquals(2, baca("a,b\r1,2\r3,4").size());
    }

    @Test
    void barisTerakhirTanpaAkhirBaris() throws IOException {
        assertEquals("4", baca("a,b\n1,2\n3,4").get(1).get("b"));
    }

    @Test
    void barisKosongDilewati() throws IOException {
        assertEquals(2, baca("a,b\n\n1,2\n\r\n3,4\n\n").size());
    }

    @Test
    void selKurangDiisiKosongDanBerlebihDiabaikan() throws IOException {
        List<Map<String, String>> hasil = baca("a,b,c\n1\n1,2,3,4\n");
        assertEquals(Map.of("a", "1", "b", "", "c", ""), hasil.get(0));
        assertEquals(Map.of("a", "1", "b", "2", "c", "3"), hasil.get(1));
    }

    @Test
    void masukanKosongMenghasilkanDaftarKosong() throws IOException {
        assertTrue(baca("").isEmpty());
        assertTrue(baca("\n\n").isEmpty());
    }
}