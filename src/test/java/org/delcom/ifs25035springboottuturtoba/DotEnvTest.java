package org.delcom.ifs25035springboottuturtoba;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DotEnvTest {

    private static final String[] KUNCI = {
            "TUTURTOBA_UJI_A", "TUTURTOBA_UJI_B", "TUTURTOBA_UJI_SUDAH_ADA", "TUTURTOBA_UJI_KOMENTAR", "PATH"};

    @AfterEach
    void bersihkan() {
        for (String kunci : KUNCI) {
            System.clearProperty(kunci);
        }
    }

    @Test
    void membacaPasanganKunciNilaiDanMelewatiBarisLain(@TempDir Path dasar) throws IOException {
        Path env = dasar.resolve(".env");
        Files.writeString(env, String.join("\n",
                "# komentar",
                "",
                "   ",
                "TUTURTOBA_UJI_KOMENTAR_TANPA_SAMA_DENGAN",
                "TUTURTOBA_UJI_A = nilai-a ",
                "TUTURTOBA_UJI_B=a=b=c"));

        DotEnv.load(env);

        assertEquals("nilai-a", System.getProperty("TUTURTOBA_UJI_A"));
        assertEquals("a=b=c", System.getProperty("TUTURTOBA_UJI_B"));
        assertNull(System.getProperty("TUTURTOBA_UJI_KOMENTAR_TANPA_SAMA_DENGAN"));
    }

    @Test
    void tidakMenimpaPropertiAtauVariabelLingkungan(@TempDir Path dasar) throws IOException {
        System.setProperty("TUTURTOBA_UJI_SUDAH_ADA", "asli");
        Path env = dasar.resolve(".env");
        Files.writeString(env, "TUTURTOBA_UJI_SUDAH_ADA=baru\nPATH=dari-env-file\n");

        DotEnv.load(env);

        assertEquals("asli", System.getProperty("TUTURTOBA_UJI_SUDAH_ADA"));
        assertNull(System.getProperty("PATH"));
    }

    @Test
    void fileTidakAdaDiabaikan(@TempDir Path dasar) throws IOException {
        DotEnv.load(dasar.resolve("tidak-ada.env"));
        assertNull(System.getProperty("TUTURTOBA_UJI_A"));
    }
}
