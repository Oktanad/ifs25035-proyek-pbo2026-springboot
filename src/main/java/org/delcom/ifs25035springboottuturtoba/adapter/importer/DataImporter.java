package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Mengisi tabel TuturToba dari semua file .csv di src/main/resources/data/. Jenis tiap file dikenali
 * dari kolomnya. Bila isi CSV berubah sejak impor terakhir (dibandingkan lewat hash), semua tabel
 * dikosongkan lalu diisi ulang. Bila ada data yang rusak, impor dibatalkan dan data lama tetap aman.
 */
public class DataImporter {

    private static final Logger LOG = LoggerFactory.getLogger(DataImporter.class);
    private static final String POLA = "classpath*:data/*.csv";
    private static final String NAMA_IMPOR = "tuturtoba-data";
    private static final List<String> KOSONGKAN = List.of(
            "TRUNCATE TABLE master_rumpun RESTART IDENTITY",
            "TRUNCATE TABLE master_marga RESTART IDENTITY",
            "TRUNCATE TABLE silsilah_marga RESTART IDENTITY",
            "TRUNCATE TABLE master_partuturan RESTART IDENTITY",
            "TRUNCATE TABLE rule_partuturan RESTART IDENTITY",
            "TRUNCATE TABLE aturan_padan RESTART IDENTITY");

    private final JdbcTemplate jdbc;
    private final IRumpunRepository rumpunRepo;
    private final IMargaRepository margaRepo;
    private final ISilsilahRepository silsilahRepo;
    private final IPartuturanRepository partuturanRepo;
    private final IRulePartuturanRepository ruleRepo;
    private final IPadanRepository padanRepo;

    public DataImporter(DataSource dataSource, IRumpunRepository rumpunRepo, IMargaRepository margaRepo,
                        ISilsilahRepository silsilahRepo, IPartuturanRepository partuturanRepo,
                        IRulePartuturanRepository ruleRepo, IPadanRepository padanRepo) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.rumpunRepo = rumpunRepo;
        this.margaRepo = margaRepo;
        this.silsilahRepo = silsilahRepo;
        this.partuturanRepo = partuturanRepo;
        this.ruleRepo = ruleRepo;
        this.padanRepo = padanRepo;
    }

    public void imporJikaBerubah() throws IOException {
        Map<String, byte[]> berkas = bacaSemuaCsv();
        if (berkas.isEmpty()) {
            LOG.warn("Tidak ada file .csv di folder data; impor dilewati.");
            return;
        }
        String hashBaru = hitungHash(berkas);
        if (hashBaru.equals(hashTersimpan()) && semuaTabelTerisi()) {
            LOG.info("CSV TuturToba tidak berubah, impor dilewati.");
            return;
        }
        petakan(berkas).ifPresent(data -> isiUlang(data, hashBaru));
    }

    private Optional<DataTuturToba> petakan(Map<String, byte[]> berkas) {
        try {
            Map<String, List<Map<String, String>>> baris = new LinkedHashMap<>();
            for (Map.Entry<String, byte[]> e : berkas.entrySet()) {
                baris.put(e.getKey(), urai(e.getValue()));
            }
            return Optional.of(CsvMapper.petakanSemua(baris));
        } catch (RuntimeException e) {
            String pesan = e.getMessage();
            LOG.error("Impor dibatalkan, data CSV bermasalah: {}", pesan);
            return Optional.empty();
        }
    }

    private void isiUlang(DataTuturToba data, String hashBaru) {
        for (String perintah : KOSONGKAN) {
            jdbc.execute(perintah);
        }
        data.rumpun.forEach(rumpunRepo::save);
        data.marga.forEach(margaRepo::save);
        data.silsilah.forEach(silsilahRepo::save);
        data.partuturan.forEach(partuturanRepo::save);
        data.rules.forEach(ruleRepo::save);
        data.padan.forEach(padanRepo::save);
        catatHash(hashBaru);

        String ringkasan = data.ringkas();
        LOG.info("Impor CSV TuturToba selesai: {}", ringkasan);
        data.peringatan.forEach(p -> LOG.warn("Perhatian data: {}", p));
    }

    private String hashTersimpan() {
        return jdbc.query("SELECT hash FROM import_log WHERE nama = ?",
                (rs, n) -> rs.getString(1), NAMA_IMPOR).stream().findFirst().orElse("");
    }

    private void catatHash(String hash) {
        int diperbarui = jdbc.update("UPDATE import_log SET hash = ?, waktu = now() WHERE nama = ?",
                hash, NAMA_IMPOR);
        if (diperbarui == 0) {
            jdbc.update("INSERT INTO import_log (nama, hash, waktu) VALUES (?, ?, now())", NAMA_IMPOR, hash);
        }
    }

    private boolean semuaTabelTerisi() {
        return rumpunRepo.count() > 0 && margaRepo.count() > 0 && silsilahRepo.count() > 0
                && partuturanRepo.count() > 0 && ruleRepo.count() > 0 && padanRepo.count() > 0;
    }

    /** Membaca semua CSV di folder data, diurutkan menurut nama file supaya hash stabil. */
    private static Map<String, byte[]> bacaSemuaCsv() throws IOException {
        Resource[] sumber = new PathMatchingResourcePatternResolver().getResources(POLA);
        Arrays.sort(sumber, Comparator.comparing((Resource r) -> String.valueOf(r.getFilename())));
        Map<String, byte[]> hasil = new LinkedHashMap<>();
        for (Resource r : sumber) {
            try (InputStream in = r.getInputStream()) {
                hasil.put(String.valueOf(r.getFilename()), in.readAllBytes());
            }
        }
        return hasil;
    }

    /** Membuang BOM di awal file, lalu mengurai CSV. */
    private static List<Map<String, String>> urai(byte[] isi) {
        try {
            String teks = new String(isi, StandardCharsets.UTF_8);
            if (teks.startsWith("\uFEFF")) {
                teks = teks.substring(1);
            }
            return CsvParser.baca(new StringReader(teks));
        } catch (IOException e) {
            throw new IllegalStateException("CSV tidak bisa dibaca: " + e.getMessage(), e);
        }
    }

    private static String hitungHash(Map<String, byte[]> berkas) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (Map.Entry<String, byte[]> e : berkas.entrySet()) {
                md.update(e.getKey().getBytes(StandardCharsets.UTF_8));
                md.update(e.getValue());
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }
}