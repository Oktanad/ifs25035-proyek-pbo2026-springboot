package org.delcom.ifs25035springboottuturtoba.adapter.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageTest {

    @Test
    void membuatFolderDanMenyimpanGambar(@TempDir Path dir) throws IOException {
        Path folder = dir.resolve("unggahan");
        FileStorage storage = new FileStorage(folder.toString());
        assertTrue(Files.isDirectory(storage.getRoot()));

        String url = storage.save("Foto.PNG", new byte[]{1, 2, 3});
        assertTrue(url.startsWith("/uploads/") && url.endsWith(".png"));
        Path tersimpan = storage.getRoot().resolve(url.substring("/uploads/".length()));
        assertEquals(3L, Files.size(tersimpan));
    }

    @Test
    void menolakFormatSelainGambar(@TempDir Path dir) throws IOException {
        FileStorage storage = new FileStorage(dir.toString());
        assertThrows(IOException.class, () -> storage.save("skrip.exe", new byte[]{1}));
        assertThrows(IOException.class, () -> storage.save("tanpa-ekstensi", new byte[]{1}));
        assertThrows(IOException.class, () -> storage.save("titik-di-akhir.", new byte[]{1}));
        assertThrows(IOException.class, () -> storage.save(null, new byte[]{1}));
    }

    @Test
    void gagalMembuatFolderMelemparIllegalState(@TempDir Path dir) throws IOException {
        Path berkas = dir.resolve("bukan-folder");
        Files.writeString(berkas, "x");
        String tujuan = berkas.resolve("anak").toString();
        assertThrows(IllegalStateException.class, () -> new FileStorage(tujuan));
    }
}