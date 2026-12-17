package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.List;

/** Dasar untuk repository tabel ber-ID teks: findAll, findById, dan delete. */
public abstract class JdbcCrudRepository<T> {

    protected final JdbcTemplate jdbc;
    private final String tabel;
    private final String kolomId;
    private final String namaEntity;
    private final RowMapper<T> mapper;

    protected JdbcCrudRepository(DataSource dataSource, String tabel, String kolomId,
                                 String namaEntity, RowMapper<T> mapper) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.tabel = tabel;
        this.kolomId = kolomId;
        this.namaEntity = namaEntity;
        this.mapper = mapper;
    }

    public List<T> findAll() {
        return jdbc.query("SELECT * FROM " + tabel + " ORDER BY urutan", mapper);
    }

    public T findById(String id) throws EntityNotFoundException {
        return jdbc.query("SELECT * FROM " + tabel + " WHERE " + kolomId + " = ?", mapper, id)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        namaEntity + " dengan ID " + id + " tidak ditemukan"));
    }

    public void delete(String id) throws EntityNotFoundException {
        findById(id);
        jdbc.update("DELETE FROM " + tabel + " WHERE " + kolomId + " = ?", id);
    }
}