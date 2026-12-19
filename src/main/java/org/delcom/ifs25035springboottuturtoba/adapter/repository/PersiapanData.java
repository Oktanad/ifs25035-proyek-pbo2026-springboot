package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import java.io.IOException;
import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.adapter.importer.DataImporter;
import org.delcom.ifs25035springboottuturtoba.domain.PasswordHasher;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;

/** Langkah awal saat aplikasi menyala: buat tabel, impor CSV, lalu buat akun admin pertama. */
public final class PersiapanData {

    private PersiapanData() {
    }

    public static void jalankan(DataSource dataSource, DataImporter importer, IUserRepository users,
                                String usernameAdmin, String sandiAdmin) throws IOException {
        SchemaInitializer.initialize(dataSource);
        importer.imporJikaBerubah();
        if (users.findByUsername(usernameAdmin).isEmpty()) {
            users.save(usernameAdmin, PasswordHasher.hash(sandiAdmin), "Administrator", Role.ADMIN);
        }
    }
}