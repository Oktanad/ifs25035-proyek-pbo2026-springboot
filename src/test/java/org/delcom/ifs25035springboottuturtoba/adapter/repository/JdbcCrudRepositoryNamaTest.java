package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.RowMapper;

import static org.junit.jupiter.api.Assertions.assertThrows;

class JdbcCrudRepositoryNamaTest {

    private static final RowMapper<String> PEMETA = (rs, n) -> "";

    private static Object buat(String tabel, String kolom) {
        return new JdbcCrudRepository<String>(null, tabel, kolom, "Contoh", PEMETA) {
        };
    }

    @Test
    void namaTabelYangBerbahayaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> buat("tabel; DROP TABLE x", "id"));
        assertThrows(IllegalArgumentException.class, () -> buat("master marga", "id"));
        assertThrows(IllegalArgumentException.class, () -> buat("Tabel", "id"));
        assertThrows(IllegalArgumentException.class, () -> buat("", "id"));
        assertThrows(IllegalArgumentException.class, () -> buat(null, "id"));
    }

    @Test
    void namaKolomYangBerbahayaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> buat("tabel", "id = 1 OR 1=1 --"));
        assertThrows(IllegalArgumentException.class, () -> buat("tabel", "1id"));
        assertThrows(IllegalArgumentException.class, () -> buat("tabel", null));
    }
}