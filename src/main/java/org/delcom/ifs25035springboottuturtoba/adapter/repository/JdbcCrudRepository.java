package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.List;
import java.util.regex.Pattern;

/** Dasar untuk repository tabel ber-ID teks: findAll, findById, dan delete. */
public abstract class JdbcCrudRepository<T> {

    /** Nama tabel dan kolom tidak bisa dijadikan parameter SQL, jadi hanya bentuk yang aman yang diterima. */
    private static final Pattern NAMA_AMAN = Pattern.compile("[a-z_][a-z0-9_]*");

    protected final JdbcTemplate jdbc;
    private final String sqlSemua;
    private final String sqlCariId;
    private final String sqlHapus;
    private final String namaEntity;
    private final RowMapper<T> mapper;

    protected JdbcCrudRepository(DataSource dataSource, String tabel, String kolomId,
                                 String namaEntity, RowMapper<T> mapper) {
        String tabelAman = aman(tabel);
        String kolomAman = aman(kolomId);
        this.jdbc = new JdbcTemplate(dataSource);
        this.sqlSemua = "SELECT * FROM " + tabelAman + " ORDER BY urutan";
        this.sqlCariId = "SELECT * FROM " + tabelAman + " WHERE " + kolomAman + " = ?";
        this.sqlHapus = "DELETE FROM " + tabelAman + " WHERE " + kolomAman + " = ?";
        this.namaEntity = namaEntity;
        this.mapper = mapper;
    }

    private static String aman(String nama) {
        if (nama == null || !NAMA_AMAN.matcher(nama).matches()) {
            throw new IllegalArgumentException("Nama tabel atau kolom tidak valid: " + nama);
        }
        return nama;
    }

    public List<T> findAll() {
        return jdbc.query(sqlSemua, mapper);
    }

    public T findById(String id) throws EntityNotFoundException {
        return jdbc.query(sqlCariId, mapper, id)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        namaEntity + " dengan ID " + id + " tidak ditemukan"));
    }

    public void delete(String id) throws EntityNotFoundException {
        findById(id);
        jdbc.update(sqlHapus, id);
    }
}