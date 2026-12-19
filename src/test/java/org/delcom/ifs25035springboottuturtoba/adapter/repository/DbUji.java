package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import java.util.UUID;
import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.adapter.importer.DataImporter;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Pembantu test: database H2 baru (mode PostgreSQL) berisi skema kosong. */
public final class DbUji {

    private DbUji() {
    }

    public static DataSource baru() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        DriverManagerDataSource sumber = new DriverManagerDataSource(url, "sa", "");
        SchemaInitializer.initialize(sumber);
        return sumber;
    }

    public static DataImporter importer(DataSource dataSource) {
        return new DataImporter(dataSource,
                new JdbcRumpunRepository(dataSource), new JdbcMargaRepository(dataSource),
                new JdbcSilsilahRepository(dataSource), new JdbcPartuturanRepository(dataSource),
                new JdbcRulePartuturanRepository(dataSource), new JdbcPadanRepository(dataSource));
    }
}