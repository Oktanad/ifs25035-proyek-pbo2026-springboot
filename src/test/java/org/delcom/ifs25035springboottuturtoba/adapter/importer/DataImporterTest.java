package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.DbUji;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcMargaRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcPadanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.adapter.repository.JdbcSilsilahRepository;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

/** Memakai berkas CSV asli di src/main/resources/data. */
class DataImporterTest {

    private final DataSource ds = DbUji.baru();
    private final JdbcRumpunRepository rumpun = new JdbcRumpunRepository(ds);
    private final JdbcMargaRepository marga = new JdbcMargaRepository(ds);
    private final JdbcSilsilahRepository silsilah = new JdbcSilsilahRepository(ds);
    private final JdbcPartuturanRepository partuturan = new JdbcPartuturanRepository(ds);
    private final JdbcRulePartuturanRepository rule = new JdbcRulePartuturanRepository(ds);
    private final JdbcPadanRepository padan = new JdbcPadanRepository(ds);

    @Test
    void imporPertamaMengisiSemuaTabel() throws IOException {
        DbUji.importer(ds).imporJikaBerubah();

        assertTrue(rumpun.count() > 0);
        assertTrue(marga.count() > 0);
        assertTrue(silsilah.count() > 0);
        assertTrue(partuturan.count() > 0);
        assertTrue(rule.count() > 0);
        assertTrue(padan.count() > 0);
        Integer catatan = new JdbcTemplate(ds).queryForObject("SELECT COUNT(*) FROM import_log", Integer.class);
        assertEquals(1, catatan);
    }

    @Test
    void imporKeduaDilewatiBilaCsvSamaDanTabelTerisi() throws IOException, EntityNotFoundException {
        DataImporter importer = DbUji.importer(ds);
        importer.imporJikaBerubah();
        int awal = marga.count();

        marga.delete("MRG_001");
        importer.imporJikaBerubah();

        assertEquals(awal - 1, marga.count());
    }

    @Test
    void tabelKosongDiisiUlangMeskipunCsvSama() throws IOException {
        DataImporter importer = DbUji.importer(ds);
        importer.imporJikaBerubah();
        int awal = marga.count();

        new JdbcTemplate(ds).update("DELETE FROM master_rumpun");
        importer.imporJikaBerubah();

        assertTrue(rumpun.count() > 0);
        assertEquals(awal, marga.count());
    }
}