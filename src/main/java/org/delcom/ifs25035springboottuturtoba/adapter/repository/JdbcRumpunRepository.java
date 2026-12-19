package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRumpunRepository;
import org.springframework.jdbc.core.RowMapper;

public class JdbcRumpunRepository extends JdbcCrudRepository<Rumpun> implements IRumpunRepository {

    private static final RowMapper<Rumpun> PEMETA = (rs, n) -> new Rumpun(
            rs.getString("id_rumpun"), rs.getString("nama_rumpun"), rs.getString("golongan_utama"),
            rs.getString("leluhur_pangkal"), rs.getString("jalur_silsilah_rumpun"),
            rs.getString("marga_induk_utama"), rs.getString("keterangan_adat"));

    public JdbcRumpunRepository(DataSource dataSource) {
        super(dataSource, "Rumpun",
                "SELECT * FROM master_rumpun ORDER BY urutan",
                "SELECT * FROM master_rumpun WHERE id_rumpun = ?",
                "DELETE FROM master_rumpun WHERE id_rumpun = ?",
                PEMETA);
    }

    @Override
    public Rumpun save(Rumpun r) {
        jdbc.update("""
                INSERT INTO master_rumpun (id_rumpun, nama_rumpun, golongan_utama, leluhur_pangkal,
                    jalur_silsilah_rumpun, marga_induk_utama, keterangan_adat)
                VALUES (?,?,?,?,?,?,?)
                """,
                r.idRumpun(), r.nama(), r.golonganUtama(), r.leluhurPangkal(), r.jalurSilsilah(),
                r.margaIndukUtama(), r.keteranganAdat());
        return r;
    }

    @Override
    public Rumpun update(Rumpun r) throws EntityNotFoundException {
        findById(r.idRumpun());
        jdbc.update("""
                UPDATE master_rumpun SET nama_rumpun = ?, golongan_utama = ?, leluhur_pangkal = ?,
                    jalur_silsilah_rumpun = ?, marga_induk_utama = ?, keterangan_adat = ?
                WHERE id_rumpun = ?
                """,
                r.nama(), r.golonganUtama(), r.leluhurPangkal(), r.jalurSilsilah(),
                r.margaIndukUtama(), r.keteranganAdat(), r.idRumpun());
        return r;
    }
}