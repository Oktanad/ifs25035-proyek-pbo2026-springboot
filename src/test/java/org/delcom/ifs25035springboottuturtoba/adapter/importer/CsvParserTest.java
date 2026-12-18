package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvParserTest {

    private static List<Map<String, String>> baca(String csv) throws IOException {
        return CsvParser.baca(new StringReader(csv));
    }

    @Test
    void barisPertamaMenjadiNamaKolom() throws IOException {
        List<Map<String, String>> hasil = baca("id,nama\n1,Siregar\n2,Panjaitan\n");
        assertEquals(2, hasil.size());
        assertEquals("1", hasil.get(0).get("id"));
        assertEquals("Panjaitan", hasil.get(1).get("nama"));
    }

    @Test
    void mengenaliKutipKomaDanBarisBaruDiDalamKutip() throws IOException {
        List<Map<String, String>> hasil = baca("a,b\n\"x, y\",\"baris1\nbaris2\"\n\"dia berkata \"\"ya\"\"\",z\n");
        assertEquals("x, y", hasil.get(0).get("a"));
        assertEquals("baris1\nbaris2", hasil.get(0).get("b"));
        assertEquals("dia berkata \"ya\"", hasil.get(1).get("a"));
    }

    @Test
    void membuangBomDanMenerimaCrlfDanCrSaja() throws IOException {
        List<Map<String, String>> hasil = baca("\uFEFFid,nama\r\n1,A\r\n2,B\r3,C");
        assertEquals(3, hasil.size());
        assertEquals("1", hasil.get(0).get("id"));
        assertEquals("B", hasil.get(1).get("nama"));
        assertEquals("C", hasil.get(2).get("nama"));
    }

    @Test
    void barisKosongDilewatiDanKolomKurangDiisiKosong() throws IOException {
        List<Map<String, String>> hasil = baca("a,b,c\n\n1,2\n , ,\n3,4,5\n");
        assertEquals(2, hasil.size());
        assertEquals("", hasil.get(0).get("c"));
        assertEquals("5", hasil.get(1).get("c"));
    }

    @Test
    void masukanKosongMenghasilkanDaftarKosong() throws IOException {
        assertTrue(baca("").isEmpty());
        assertTrue(baca("\n\n").isEmpty());
        assertTrue(baca("id,nama").isEmpty());
    }

    @Test
    void kutipTidakDitutupDiperlakukanSampaiAkhirDanReaderTanpaMark() throws IOException {
        InputStreamReader tanpaMark = new InputStreamReader(
                new ByteArrayInputStream("k\n\"belum,tutup".getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8);
        List<Map<String, String>> hasil = CsvParser.baca(tanpaMark);
        assertEquals(1, hasil.size());
        assertEquals("belum,tutup", hasil.get(0).get("k"));
    }

    @Test
    void namaKolomDipangkasSpasinya() throws IOException {
        List<Map<String, String>> hasil = baca(" id , nama \n1,A\n");
        assertEquals("A", hasil.get(0).get("nama"));
    }
}