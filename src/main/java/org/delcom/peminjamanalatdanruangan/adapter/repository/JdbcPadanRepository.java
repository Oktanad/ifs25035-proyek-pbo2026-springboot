package org.delcom.peminjamanalatdanruangan.adapter.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.Padan;
import org.delcom.peminjamanalatdanruangan.domain.exception.EntityNotFoundException;
import org.delcom.peminjamanalatdanruangan.domain.repository.IPadanRepository;

import javax.sql.DataSource;

public class JdbcPadanRepository extends JdbcCrudRepository<Padan> implements IPadanRepository {

    public JdbcPadanRepository(DataSource dataSource) {
        super(dataSource, "aturan_padan", "id_padan", "Padan", (rs, n) -> new Padan(
                rs.getString("id_padan"), rs.getString("marga_a"), rs.getString("marga_b"),
                rs.getString("cakupan_padan"), rs.getString("keterangan_adat")));
    }

    @Override
    public Padan save(Padan p) {
        jdbc.update("""
                INSERT INTO aturan_padan (id_padan, marga_a, marga_b, cakupan_padan, keterangan_adat)
                VALUES (?,?,?,?,?)
                """,
                p.idPadan(), p.margaA(), p.margaB(), p.cakupan(), p.keterangan());
        return p;
    }

    @Override
    public Padan update(Padan p) throws EntityNotFoundException {
        findById(p.idPadan());
        jdbc.update("""
                UPDATE aturan_padan SET marga_a = ?, marga_b = ?, cakupan_padan = ?, keterangan_adat = ?
                WHERE id_padan = ?
                """,
                p.margaA(), p.margaB(), p.cakupan(), p.keterangan(), p.idPadan());
        return p;
    }
}