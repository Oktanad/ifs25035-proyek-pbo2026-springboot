package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.springframework.jdbc.core.RowMapper;

public class JdbcMargaRepository extends JdbcCrudRepository<Marga> implements IMargaRepository {

    private static final RowMapper<Marga> PEMETA = (rs, n) -> new Marga(
            rs.getString("id_marga"), rs.getString("nama_marga"), rs.getString("rumpun_utama"),
            rs.getString("marga_induk"), rs.getString("sub_marga_cabang"), rs.getString("jalur_silsilah"));

    public JdbcMargaRepository(DataSource dataSource) {
        super(dataSource, "Marga",
                "SELECT * FROM master_marga ORDER BY urutan",
                "SELECT * FROM master_marga WHERE id_marga = ?",
                "DELETE FROM master_marga WHERE id_marga = ?",
                PEMETA);
    }

    @Override
    public Marga save(Marga m) {
        jdbc.update("""
                INSERT INTO master_marga (id_marga, nama_marga, rumpun_utama, marga_induk,
                    sub_marga_cabang, jalur_silsilah)
                VALUES (?,?,?,?,?,?)
                """,
                m.idMarga(), m.nama(), m.rumpunUtama(), m.margaInduk(), m.subMargaCabang(), m.jalurSilsilah());
        return m;
    }

    @Override
    public Marga update(Marga m) throws EntityNotFoundException {
        findById(m.idMarga());
        jdbc.update("""
                UPDATE master_marga SET nama_marga = ?, rumpun_utama = ?, marga_induk = ?,
                    sub_marga_cabang = ?, jalur_silsilah = ?
                WHERE id_marga = ?
                """,
                m.nama(), m.rumpunUtama(), m.margaInduk(), m.subMargaCabang(), m.jalurSilsilah(), m.idMarga());
        return m;
    }
}