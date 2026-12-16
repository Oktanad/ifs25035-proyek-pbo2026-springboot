package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Menjalankan impor CSV sungguhan ke H2. Sengaja tanpa @Transactional: TRUNCATE di H2 meng-commit
 * transaksi, dan setelah tes ini seluruh tabel sudah terisi kembali dengan data yang sama.
 */
@SpringBootTest
class DataImporterIntegrationTest {

    @Autowired
    private DataImporter importer;
    @Autowired
    private DataSource dataSource;
    @Autowired
    private IRumpunRepository rumpunRepo;
    @Autowired
    private IMargaRepository margaRepo;
    @Autowired
    private ISilsilahRepository silsilahRepo;
    @Autowired
    private IPartuturanRepository partuturanRepo;
    @Autowired
    private IRulePartuturanRepository ruleRepo;
    @Autowired
    private IPadanRepository padanRepo;

    private List<Integer> hitung() {
        return List.of(rumpunRepo.count(), margaRepo.count(), silsilahRepo.count(),
                partuturanRepo.count(), ruleRepo.count(), padanRepo.count());
    }

    @Test
    void imporDilewatiBilaCsvTidakBerubahDanDiulangBilaHashBerubah() throws IOException {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        importer.imporJikaBerubah();
        List<Integer> awal = hitung();

        // CSV tidak berubah: dilewati, jumlah data sama
        importer.imporJikaBerubah();
        assertEquals(awal, hitung());

        // Hash lama berbeda: semua tabel dikosongkan lalu diisi ulang
        jdbc.update("UPDATE import_log SET hash = 'hash-lama'");
        importer.imporJikaBerubah();
        assertEquals(awal, hitung());
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM import_log", Integer.class));

        // Catatan impor hilang: dibuat baru
        jdbc.update("DELETE FROM import_log");
        importer.imporJikaBerubah();
        assertEquals(awal, hitung());
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM import_log", Integer.class));
    }
}
