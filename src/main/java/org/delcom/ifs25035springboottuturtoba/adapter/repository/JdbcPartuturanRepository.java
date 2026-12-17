package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;

import javax.sql.DataSource;

public class JdbcPartuturanRepository extends JdbcCrudRepository<Partuturan>
        implements IPartuturanRepository {

    public JdbcPartuturanRepository(DataSource dataSource) {
        super(dataSource, "master_partuturan", "id_tutur", "rules_partuturan.csv", (rs, n) -> new Partuturan(
                rs.getString("id_tutur"), rs.getString("nama_panggilan"),
                rs.getString("kategori_dalihan"), rs.getString("gender_target"),
                rs.getString("tingkat_generasi"), rs.getString("penjelasan_singkat")));
    }

    @Override
    public Partuturan save(Partuturan p) {
        jdbc.update("""
                INSERT INTO master_partuturan (id_tutur, nama_panggilan, kategori_dalihan, gender_target,
                    tingkat_generasi, penjelasan_singkat)
                VALUES (?,?,?,?,?,?)
                """,
                p.idTutur(), p.namaPanggilan(), p.kategoriDalihan(), p.genderTarget(),
                p.tingkatGenerasi(), p.penjelasan());
        return p;
    }

    @Override
    public Partuturan update(Partuturan p) throws EntityNotFoundException {
        findById(p.idTutur());
        jdbc.update("""
                UPDATE master_partuturan SET nama_panggilan = ?, kategori_dalihan = ?, gender_target = ?,
                    tingkat_generasi = ?, penjelasan_singkat = ?
                WHERE id_tutur = ?
                """,
                p.namaPanggilan(), p.kategoriDalihan(), p.genderTarget(),
                p.tingkatGenerasi(), p.penjelasan(), p.idTutur());
        return p;
    }
}