package org.delcom.ifs25035springboottuturtoba.adapter.repository;

import javax.sql.DataSource;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.springframework.jdbc.core.RowMapper;

public class JdbcPadanRepository extends JdbcCrudRepository<Padan> implements IPadanRepository {

    private static final RowMapper<Padan> PEMETA = (rs, n) -> new Padan(
            rs.getString("id_padan"), rs.getString("marga_a"), rs.getString("marga_b"),
            rs.getString("cakupan_padan"), rs.getString("mencakup_seluruh_keturunan"),
            rs.getString("keterangan_adat"));

    public JdbcPadanRepository(DataSource dataSource) {
        super(dataSource, "Padan",
                "SELECT * FROM aturan_padan ORDER BY urutan",
                "SELECT * FROM aturan_padan WHERE id_padan = ?",
                "DELETE FROM aturan_padan WHERE id_padan = ?",
                PEMETA);
    }

    @Override
    public Padan save(Padan p) {
        jdbc.update("""
                INSERT INTO aturan_padan (id_padan, marga_a, marga_b, cakupan_padan,
                    mencakup_seluruh_keturunan, keterangan_adat)
                VALUES (?,?,?,?,?,?)
                """,
                p.idPadan(), p.margaA(), p.margaB(), p.cakupan(), p.mencakupSeluruh(), p.keterangan());
        return p;
    }

    @Override
    public Padan update(Padan p) throws EntityNotFoundException {
        findById(p.idPadan());
        jdbc.update("""
                UPDATE aturan_padan SET marga_a = ?, marga_b = ?, cakupan_padan = ?,
                    mencakup_seluruh_keturunan = ?, keterangan_adat = ?
                WHERE id_padan = ?
                """,
                p.margaA(), p.margaB(), p.cakupan(), p.mencakupSeluruh(), p.keterangan(), p.idPadan());
        return p;
    }
}