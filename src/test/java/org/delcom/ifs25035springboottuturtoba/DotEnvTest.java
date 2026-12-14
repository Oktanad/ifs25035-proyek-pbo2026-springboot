package org.delcom.ifs25035springboottuturtoba;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DotEnvTest {

    @Test
    void membacaPasanganKunciNilaiDanMelewatiKomentarDanBarisRusak(@TempDir Path dir) throws IOException {
        Path file = dir.resolve(".env");
        Files.writeString(file, "# komentar\n\nTT_TEST_A = nilai-a\nTT_TEST_B=b=c\nbaris-tanpa-sama-dengan\n");
        try {
            DotEnv.load(file);
            assertEquals("nilai-a", System.getProperty("TT_TEST_A"));
            assertEquals("b=c", System.getProperty("TT_TEST_B"));
            assertNull(System.getProperty("baris-tanpa-sama-dengan"));
        } finally {
            System.clearProperty("TT_TEST_A");
            System.clearProperty("TT_TEST_B");
        }
    }

    @Test
    void nilaiYangSudahAdaTidakDitimpa(@TempDir Path dir) throws IOException {
        Path file = dir.resolve(".env");
        Files.writeString(file, "TT_TEST_C=dari-file\n");
        System.setProperty("TT_TEST_C", "dari-sistem");
        try {
            DotEnv.load(file);
            assertEquals("dari-sistem", System.getProperty("TT_TEST_C"));
        } finally {
            System.clearProperty("TT_TEST_C");
        }
    }

    @Test
    void fileTidakAdaTidakMelemparError(@TempDir Path dir) throws IOException {
        DotEnv.load(dir.resolve("tidak-ada.env"));
        assertNull(System.getProperty("TT_TEST_D"));
    }
}