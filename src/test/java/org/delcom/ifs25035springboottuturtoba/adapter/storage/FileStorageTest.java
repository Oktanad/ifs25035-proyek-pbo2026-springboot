package org.delcom.ifs25035springboottuturtoba.adapter.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageTest {

    @Test
    void membuatFolderDanMenyimpanGambar(@TempDir Path dasar) throws IOException {
        Path folder = dasar.resolve("unggahan");
        FileStorage storage = new FileStorage(folder.toString());

        assertEquals(folder.toAbsolutePath().normalize(), storage.getRoot());
        assertTrue(Files.isDirectory(folder));

        byte[] isi = {1, 2, 3};
        String path = storage.save("Foto.PNG", isi);

        assertTrue(path.startsWith("/uploads/"));
        assertTrue(path.endsWith(".png"));
        Path tersimpan = storage.getRoot().resolve(path.substring("/uploads/".length()));
        assertArrayEquals(isi, Files.readAllBytes(tersimpan));
    }

    @Test
    void menolakFormatYangBukanGambar(@TempDir Path dasar) {
        FileStorage storage = new FileStorage(dasar.toString());
        byte[] isi = {1};

        assertThrows(IOException.class, () -> storage.save("virus.exe", isi));
        assertThrows(IOException.class, () -> storage.save("tanpa-ekstensi", isi));
        assertThrows(IOException.class, () -> storage.save("berakhir-titik.", isi));
        assertThrows(IOException.class, () -> storage.save(null, isi));
    }

    @Test
    void gagalMembuatFolderMenghasilkanIllegalState(@TempDir Path dasar) throws IOException {
        Path berkas = Files.writeString(dasar.resolve("bukan-folder"), "x");
        String tujuan = berkas.resolve("anak").toString();

        assertThrows(IllegalStateException.class, () -> new FileStorage(tujuan));
    }
}
