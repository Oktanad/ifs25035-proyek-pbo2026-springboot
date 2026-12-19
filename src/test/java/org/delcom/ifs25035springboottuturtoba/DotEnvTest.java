package org.delcom.ifs25035springboottuturtoba;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {

    private static final String SATU = "DOTENV_UJI_SATU";
    private static final String DUA = "DOTENV_UJI_DUA";

    @TempDir
    Path folder;

    @AfterEach
    void bersihkan() {
        System.clearProperty(SATU);
        System.clearProperty(DUA);
    }

    @Test
    void membacaKunciDanNilaiSambilMengabaikanBarisLain() throws IOException {
        Path berkas = folder.resolve(".env");
        Files.writeString(berkas,
                "# komentar\n\n" + SATU + "= nilai satu \nBARISRUSAK\n=tanpaKunci\n" + DUA + "=a=b\n");

        DotEnv.load(berkas);

        assertEquals("nilai satu", System.getProperty(SATU));
        assertEquals("a=b", System.getProperty(DUA));
    }

    @Test
    void berkasTidakAdaDiabaikan() throws IOException {
        DotEnv.load(folder.resolve("tidak-ada.env"));

        assertNull(System.getProperty(SATU));
    }

    @Test
    void propertiYangSudahAdaTidakDitimpa() throws IOException {
        System.setProperty(SATU, "asli");
        Path berkas = folder.resolve(".env");
        Files.writeString(berkas, SATU + "=baru\n");

        DotEnv.load(berkas);

        assertEquals("asli", System.getProperty(SATU));
    }
}