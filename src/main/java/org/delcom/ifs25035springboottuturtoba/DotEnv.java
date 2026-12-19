package org.delcom.ifs25035springboottuturtoba;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Membaca berkas .env (bila ada) dan menjadikannya system property. Variabel OS tidak ditimpa. */
public final class DotEnv {

    private DotEnv() {
    }

    public static void load() throws IOException {
        load(Path.of(".env"));
    }

    static void load(Path berkas) throws IOException {
        if (!Files.exists(berkas)) {
            return;
        }
        for (String mentah : Files.readAllLines(berkas)) {
            terapkan(mentah.trim());
        }
    }

    private static void terapkan(String baris) {
        int tandaSama = baris.indexOf('=');
        if (baris.isEmpty() || baris.charAt(0) == '#' || tandaSama < 1) {
            return;
        }
        String kunci = baris.substring(0, tandaSama).trim();
        String nilai = baris.substring(tandaSama + 1).trim();
        if (System.getenv(kunci) == null && System.getProperty(kunci) == null) {
            System.setProperty(kunci, nilai);
        }
    }
}