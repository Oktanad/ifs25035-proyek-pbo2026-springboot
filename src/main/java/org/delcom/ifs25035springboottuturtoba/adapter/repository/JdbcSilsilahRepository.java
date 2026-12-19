package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;
import org.springframework.jdbc.core.RowMapper;

public class JdbcSilsilahRepository extends JdbcCrudRepository<Silsilah> implements ISilsilahRepository {

    private static final RowMapper<Silsilah> PEMETA = (rs, n) -> new Silsilah(
            rs.getString("id_silsilah"), rs.getString("nama_marga"), rs.getString("rumpun_utama"),
            rs.getString("marga_induk"), rs.getInt("generasi_ke"), rs.getString("jalur_silsilah"));

    public JdbcSilsilahRepository(DataSource dataSource) {
        super(dataSource, "Silsilah",
                "SELECT * FROM silsilah_marga ORDER BY urutan",
                "SELECT * FROM silsilah_marga WHERE id_silsilah = ?",
                "DELETE FROM silsilah_marga WHERE id_silsilah = ?",
                PEMETA);
    }

    @Override
    public Silsilah save(Silsilah s) {
        jdbc.update("""
                INSERT INTO silsilah_marga (id_silsilah, nama_marga, rumpun_utama, marga_induk,
                    generasi_ke, jalur_silsilah)
                VALUES (?,?,?,?,?,?)
                """,
                s.idSilsilah(), s.nama(), s.rumpunUtama(), s.margaInduk(), s.generasiKe(), s.jalurSilsilah());
        return s;
    }

    @Override
    public Silsilah update(Silsilah s) throws EntityNotFoundException {
        findById(s.idSilsilah());
        jdbc.update("""
                UPDATE silsilah_marga SET nama_marga = ?, rumpun_utama = ?, marga_induk = ?,
                    generasi_ke = ?, jalur_silsilah = ?
                WHERE id_silsilah = ?
                """,
                s.nama(), s.rumpunUtama(), s.margaInduk(), s.generasiKe(), s.jalurSilsilah(), s.idSilsilah());
        return s;
    }
}