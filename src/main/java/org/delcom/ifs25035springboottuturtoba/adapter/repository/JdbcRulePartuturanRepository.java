package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IRulePartuturanRepository;
import org.springframework.jdbc.core.RowMapper;

public class JdbcRulePartuturanRepository extends JdbcCrudRepository<RulePartuturan>
        implements IRulePartuturanRepository {

    private static final RowMapper<RulePartuturan> PEMETA = (rs, n) -> new RulePartuturan(
            rs.getString("id_rule"), rs.getInt("prioritas"), rs.getString("kode_kondisi"),
            rs.getString("deskripsi_kondisi"),
            JenisKelamin.valueOf(rs.getString("gender_a")),
            JenisKelamin.valueOf(rs.getString("gender_b")),
            RelasiUsia.valueOf(rs.getString("relasi_usia")),
            rs.getString("panggilan_a_ke_b"), rs.getString("panggilan_b_ke_a"),
            rs.getString("kategori_dalihan_b"), rs.getString("catatan_logika"));

    public JdbcRulePartuturanRepository(DataSource dataSource) {
        super(dataSource, "Rule partuturan",
                "SELECT * FROM rule_partuturan ORDER BY urutan",
                "SELECT * FROM rule_partuturan WHERE id_rule = ?",
                "DELETE FROM rule_partuturan WHERE id_rule = ?",
                PEMETA);
    }

    @Override
    public RulePartuturan save(RulePartuturan r) {
        jdbc.update("""
                INSERT INTO rule_partuturan (id_rule, prioritas, kode_kondisi, deskripsi_kondisi, gender_a,
                    gender_b, relasi_usia, panggilan_a_ke_b, panggilan_b_ke_a, kategori_dalihan_b, catatan_logika)
                VALUES (?,?,?,?,?,?,?,?,?,?,?)
                """,
                r.idRule(), r.prioritas(), r.kodeKondisi(), r.deskripsiKondisi(), r.genderA().name(),
                r.genderB().name(), r.relasiUsia().name(), r.panggilanAKeB(), r.panggilanBKeA(),
                r.kategoriDalihanB(), r.catatanLogika());
        return r;
    }

    @Override
    public RulePartuturan update(RulePartuturan r) throws EntityNotFoundException {
        findById(r.idRule());
        jdbc.update("""
                UPDATE rule_partuturan SET prioritas = ?, kode_kondisi = ?, deskripsi_kondisi = ?,
                    gender_a = ?, gender_b = ?, relasi_usia = ?, panggilan_a_ke_b = ?,
                    panggilan_b_ke_a = ?, kategori_dalihan_b = ?, catatan_logika = ?
                WHERE id_rule = ?
                """,
                r.prioritas(), r.kodeKondisi(), r.deskripsiKondisi(), r.genderA().name(),
                r.genderB().name(), r.relasiUsia().name(), r.panggilanAKeB(), r.panggilanBKeA(),
                r.kategoriDalihanB(), r.catatanLogika(), r.idRule());
        return r;
    }
}