package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import java.util.List;
import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

/**
 * Dasar untuk repository tabel ber-ID teks. Semua SQL berupa teks tetap yang diberikan subclass,
 * tidak ada SQL yang disusun dari masukan.
 */
public abstract class JdbcCrudRepository<T> {

    protected final JdbcTemplate jdbc;
    private final String namaEntity;
    private final String sqlSemua;
    private final String sqlCariId;
    private final String sqlHapus;
    private final RowMapper<T> pemeta;

    protected JdbcCrudRepository(DataSource dataSource, String namaEntity, String sqlSemua,
                                 String sqlCariId, String sqlHapus, RowMapper<T> pemeta) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.namaEntity = namaEntity;
        this.sqlSemua = sqlSemua;
        this.sqlCariId = sqlCariId;
        this.sqlHapus = sqlHapus;
        this.pemeta = pemeta;
    }

    public List<T> findAll() {
        return jdbc.query(sqlSemua, pemeta);
    }

    public T findById(String id) throws EntityNotFoundException {
        return jdbc.query(sqlCariId, pemeta, id).stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        namaEntity + " dengan ID " + id + " tidak ditemukan"));
    }

    public void delete(String id) throws EntityNotFoundException {
        findById(id);
        jdbc.update(sqlHapus, id);
    }
}