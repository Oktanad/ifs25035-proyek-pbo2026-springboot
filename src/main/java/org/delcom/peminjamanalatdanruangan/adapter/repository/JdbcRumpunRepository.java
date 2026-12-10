package org.delcom.peminjamanalatdanruangan.adapter.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.Rumpun;
import org.delcom.peminjamanalatdanruangan.domain.exception.EntityNotFoundException;
import org.delcom.peminjamanalatdanruangan.domain.repository.IRumpunRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.List;

public class JdbcRumpunRepository implements IRumpunRepository {

    private static final RowMapper<Rumpun> MAPPER = (rs, n) -> new Rumpun(
            rs.getInt("id"),
            rs.getString("nama"),
            rs.getString("induk"),
            rs.getString("keturunan"),
            rs.getString("keterangan"),
            rs.getString("kelompok"));

    private final JdbcTemplate jdbc;

    public JdbcRumpunRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public Rumpun save(Rumpun item) {
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO rumpun (nama, induk, keturunan, keterangan, kelompok) VALUES (?,?,?,?,?)",
                item.getNama(),
                item.getInduk(),
                item.getKeturunan(),
                item.getKeterangan(),
                item.getKelompok());
        item.setId(id);
        return item;
    }

    @Override
    public List<Rumpun> findAll() {
        return jdbc.query("SELECT * FROM rumpun ORDER BY id", MAPPER);
    }

    @Override
    public Rumpun findById(Integer id) throws EntityNotFoundException {
        return jdbc.query("SELECT * FROM rumpun WHERE id = ?", MAPPER, id)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Rumpun dengan ID " + id + " tidak ditemukan"));
    }

    @Override
    public Rumpun update(Rumpun item) throws EntityNotFoundException {
        findById(item.getId());
        jdbc.update("UPDATE rumpun SET nama = ?, induk = ?, keturunan = ?, keterangan = ?, kelompok = ? WHERE id = ?",
                item.getNama(),
                item.getInduk(),
                item.getKeturunan(),
                item.getKeterangan(),
                item.getKelompok(),
                item.getId());
        return item;
    }

    @Override
    public void delete(Integer id) throws EntityNotFoundException {
        findById(id);
        jdbc.update("DELETE FROM rumpun WHERE id = ?", id);
    }
}