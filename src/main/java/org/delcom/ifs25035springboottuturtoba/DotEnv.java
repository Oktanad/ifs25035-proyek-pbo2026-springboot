package org.delcom.ifs25035springboottuturtoba;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DotEnv {

    private DotEnv() {
    }

    public static void load() throws IOException {
        load(Path.of(".env"));
    }

    static void load(Path file) throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        for (String raw : Files.readAllLines(file)) {
            aturProperti(raw.trim());
        }
    }

    private static void aturProperti(String line) {
        int idx = line.indexOf('=');
        if (line.isEmpty() || line.startsWith("#") || idx < 0) {
            return;
        }
        String key = line.substring(0, idx).trim();
        String value = line.substring(idx + 1).trim();
        if (System.getenv(key) == null && System.getProperty(key) == null) {
            System.setProperty(key, value);
        }
    }
}