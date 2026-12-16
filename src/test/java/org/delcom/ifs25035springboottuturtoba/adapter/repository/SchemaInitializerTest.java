package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SchemaInitializerTest {

    private static DataSource dataSourceBaru(String nama) {
        return new DriverManagerDataSource(
                "jdbc:h2:mem:" + nama + ";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Test
    void membuatSemuaTabelDanBolehDipanggilBerulang() {
        DataSource ds = dataSourceBaru("skema_baru");

        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds);

        JdbcTemplate jdbc = new JdbcTemplate(ds);
        for (String tabel : new String[]{"users", "import_log", "master_rumpun", "master_marga",
                "silsilah_marga", "master_partuturan", "rule_partuturan", "aturan_padan"}) {
            assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM " + tabel, Integer.class), tabel);
        }
    }

    @Test
    void tabelBentukLamaDibuangDanImporDipaksaUlang() {
        DataSource ds = dataSourceBaru("skema_lama");
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        jdbc.execute("CREATE TABLE import_log (nama VARCHAR(100) PRIMARY KEY, hash VARCHAR(100) NOT NULL, "
                + "waktu TIMESTAMP NOT NULL DEFAULT now())");
        jdbc.update("INSERT INTO import_log (nama, hash) VALUES ('tuturtoba-data', 'lama')");
        jdbc.execute("CREATE TABLE master_marga (id_marga VARCHAR(80) PRIMARY KEY, level_hierarki INTEGER)");
        jdbc.execute("CREATE TABLE aturan_padan (id_padan VARCHAR(80) PRIMARY KEY)");

        SchemaInitializer.initialize(ds);

        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM master_marga WHERE sub_marga_cabang IS NULL", Integer.class));
        assertEquals(0, jdbc.queryForObject(
                "SELECT COUNT(*) FROM aturan_padan WHERE mencakup_seluruh_keturunan IS NULL", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM import_log", Integer.class));
    }
}
