package org.delcom.peminjamanalatdanruangan.adapter.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.Marga;
import org.delcom.peminjamanalatdanruangan.domain.exception.EntityNotFoundException;
import org.delcom.peminjamanalatdanruangan.domain.repository.IMargaRepository;

import javax.sql.DataSource;

public class JdbcMargaRepository extends JdbcCrudRepository<Marga> implements IMargaRepository {

    public JdbcMargaRepository(DataSource dataSource) {
        super(dataSource, "master_marga", "id_marga", "Marga", (rs, n) -> new Marga(
                rs.getString("id_marga"), rs.getString("nama_marga"), rs.getString("parent_id"),
                rs.getInt("level_hierarki"), rs.getString("golongan_besar"),
                rs.getString("rumpun_utama"), rs.getString("marga_induk"),
                rs.getBoolean("status_mandiri"), rs.getString("catatan_adat")));
    }

    @Override
    public Marga save(Marga m) {
        jdbc.update("""
                INSERT INTO master_marga (id_marga, nama_marga, parent_id, level_hierarki, golongan_besar,
                    rumpun_utama, marga_induk, status_mandiri, catatan_adat)
                VALUES (?,?,?,?,?,?,?,?,?)
                """,
                m.idMarga(), m.nama(), m.parentId(), m.level(), m.golonganBesar(),
                m.rumpunUtama(), m.margaInduk(), m.mandiri(), m.catatan());
        return m;
    }

    @Override
    public Marga update(Marga m) throws EntityNotFoundException {
        findById(m.idMarga());
        jdbc.update("""
                UPDATE master_marga SET nama_marga = ?, parent_id = ?, level_hierarki = ?, golongan_besar = ?,
                    rumpun_utama = ?, marga_induk = ?, status_mandiri = ?, catatan_adat = ?
                WHERE id_marga = ?
                """,
                m.nama(), m.parentId(), m.level(), m.golonganBesar(),
                m.rumpunUtama(), m.margaInduk(), m.mandiri(), m.catatan(), m.idMarga());
        return m;
    }
}