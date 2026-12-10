package org.delcom.peminjamanalatdanruangan.adapter.importer;

import org.delcom.peminjamanalatdanruangan.domain.repository.IMargaRepository;
import org.delcom.peminjamanalatdanruangan.domain.repository.IPadanRepository;
import org.delcom.peminjamanalatdanruangan.domain.repository.IPartuturanRepository;
import org.delcom.peminjamanalatdanruangan.domain.repository.IRulePartuturanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/**
 * Mengisi tabel TuturToba dari empat CSV di src/main/resources/data/.
 * Bila isi salah satu CSV berubah sejak impor terakhir (dibandingkan lewat hash), keempat tabel
 * dikosongkan lalu diisi ulang. Bila ada data yang rusak, impor dibatalkan dan data lama tetap aman.
 */
public class DataImporter {

    private static final String FOLDER = "data/";
    private static final String CSV_MARGA = FOLDER + "master_marga.csv";
    private static final String CSV_PARTUTURAN = FOLDER + "master_partuturan.csv";
    private static final String CSV_RULE = FOLDER + "rules_partuturan.csv";
    private static final String CSV_PADAN = FOLDER + "aturan_padan.csv";
    private static final String NAMA_IMPOR = "tuturtoba-data";
    private static final Logger LOG = LoggerFactory.getLogger(DataImporter.class);

    private final JdbcTemplate jdbc;
    private final IMargaRepository margaRepo;
    private final IPartuturanRepository partuturanRepo;
    private final IRulePartuturanRepository ruleRepo;
    private final IPadanRepository padanRepo;

    public DataImporter(DataSource dataSource, IMargaRepository margaRepo,
                        IPartuturanRepository partuturanRepo, IRulePartuturanRepository ruleRepo,
                        IPadanRepository padanRepo) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.margaRepo = margaRepo;
        this.partuturanRepo = partuturanRepo;
        this.ruleRepo = ruleRepo;
        this.padanRepo = padanRepo;
    }

    public void imporJikaBerubah() throws IOException {
        byte[] marga = baca(CSV_MARGA);
        byte[] partuturan = baca(CSV_PARTUTURAN);
        byte[] rule = baca(CSV_RULE);
        byte[] padan = baca(CSV_PADAN);
        if (marga == null || partuturan == null || rule == null || padan == null) {
            LOG.warn("Salah satu dari 4 CSV di src/main/resources/data tidak ditemukan; impor dilewati. "
                    + "Pastikan namanya master_marga.csv, master_partuturan.csv, "
                    + "rules_partuturan.csv, dan aturan_padan.csv.");
            return;
        }

        String hashBaru = hitungHash(marga, partuturan, rule, padan);
        String hashLama = jdbc.query("SELECT hash FROM import_log WHERE nama = ?",
                (rs, n) -> rs.getString(1), NAMA_IMPOR).stream().findFirst().orElse(null);

        if (hashBaru.equals(hashLama) && margaRepo.count() > 0) {
            LOG.info("CSV TuturToba tidak berubah, impor dilewati.");
            return;
        }

        DataTuturToba data;
        try {
            data = CsvMapper.petakan(urai(marga), urai(partuturan), urai(rule), urai(padan));
        } catch (RuntimeException e) {
            LOG.error("Impor dibatalkan, data CSV bermasalah: {}", e.getMessage());
            return;
        }

        jdbc.execute("TRUNCATE TABLE master_marga, master_partuturan, rule_partuturan, aturan_padan RESTART IDENTITY");
        data.marga.forEach(margaRepo::save);
        data.partuturan.forEach(partuturanRepo::save);
        data.rules.forEach(ruleRepo::save);
        data.padan.forEach(padanRepo::save);

        jdbc.update("""
                INSERT INTO import_log (nama, hash, waktu) VALUES (?, ?, now())
                ON CONFLICT (nama) DO UPDATE SET hash = EXCLUDED.hash, waktu = now()
                """, NAMA_IMPOR, hashBaru);

        LOG.info("Impor CSV TuturToba selesai: {}", data.ringkas());
        data.peringatan.forEach(p -> LOG.warn("Perhatian data: {}", p));
    }

    /** Memakai CsvParser milik proyek (menerima Reader). BOM di awal file dibuang dulu. */
    private static List<Map<String, String>> urai(byte[] isi) throws IOException {
        String teks = new String(isi, StandardCharsets.UTF_8);
        if (teks.startsWith("\uFEFF")) {
            teks = teks.substring(1);
        }
        return CsvParser.baca(new StringReader(teks));
    }

    private static byte[] baca(String lokasi) throws IOException {
        ClassPathResource sumber = new ClassPathResource(lokasi);
        if (!sumber.exists()) {
            return null;
        }
        try (InputStream in = sumber.getInputStream()) {
            return in.readAllBytes();
        }
    }

    private static String hitungHash(byte[]... isi) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (byte[] b : isi) {
                md.update(b);
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}