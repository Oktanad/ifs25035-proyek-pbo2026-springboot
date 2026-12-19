package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.junit.jupiter.api.Test;

class PersiapanDataTest {

    @Test
    void jalankanMengimporDataDanMembuatAdminSekali() throws IOException {
        DataSource ds = DbUji.baru();
        JdbcUserRepository users = new JdbcUserRepository(ds);

        PersiapanData.jalankan(ds, DbUji.importer(ds), users, "admin", "rahasia");
        PersiapanData.jalankan(ds, DbUji.importer(ds), users, "admin", "rahasia");

        assertEquals(1, users.count());
        User admin = users.findByUsername("admin").orElseThrow();
        assertEquals(Role.ADMIN, admin.role());
        assertTrue(PasswordHasher.verify("rahasia", admin.passwordHash()));
        assertFalse(PasswordHasher.verify("salah", admin.passwordHash()));
        assertTrue(new JdbcMargaRepository(ds).count() > 0);
    }
}