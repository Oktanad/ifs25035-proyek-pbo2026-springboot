package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;

import javax.sql.DataSource;

public class JdbcMargaRepository extends JdbcCrudRepository<Marga> implements IMargaRepository {

    public JdbcMargaRepository(DataSource dataSource) {
        super(dataSource, "master_marga", "id_marga", "Marga", (rs, n) -> new Marga(
                rs.getString("id_marga"), rs.getString("nama_marga"), rs.getString("rumpun_utama"),
                rs.getString("marga_induk"), rs.getString("sub_marga_cabang"), rs.getString("jalur_silsilah")));
    }

    @Override
    public Marga save(Marga m) {
        jdbc.update("""
                INSERT INTO master_marga (id_marga, nama_marga, rumpun_utama, marga_induk, sub_marga_cabang, jalur_silsilah)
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