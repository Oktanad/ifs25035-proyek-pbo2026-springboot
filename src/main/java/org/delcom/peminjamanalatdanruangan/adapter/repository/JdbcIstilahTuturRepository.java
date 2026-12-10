package org.delcom.peminjamanalatdanruangan.adapter.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.IstilahTutur;
import org.delcom.peminjamanalatdanruangan.domain.entity.PilarDalihan;
import org.delcom.peminjamanalatdanruangan.domain.exception.EntityNotFoundException;
import org.delcom.peminjamanalatdanruangan.domain.repository.IIstilahTuturRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.List;

public class JdbcIstilahTuturRepository implements IIstilahTuturRepository {

    private static final RowMapper<IstilahTutur> MAPPER = (rs, n) -> new IstilahTutur(
            rs.getInt("id"),
            rs.getString("istilah"),
            PilarDalihan.valueOf(rs.getString("pilar")),
            rs.getString("arti"),
            rs.getString("keterangan"),
            rs.getString("sumber"));

    private final JdbcTemplate jdbc;

    public JdbcIstilahTuturRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public IstilahTutur save(IstilahTutur item) {
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO istilah_tutur (istilah, pilar, arti, keterangan, sumber) VALUES (?,?,?,?,?)",
                item.getIstilah(),
                item.getPilar().name(),
                item.getArti(),
                item.getKeterangan(),
                item.getSumber());
        item.setId(id);
        return item;
    }

    @Override
    public List<IstilahTutur> findAll() {
        return jdbc.query("SELECT * FROM istilah_tutur ORDER BY id", MAPPER);
    }

    @Override
    public IstilahTutur findById(Integer id) throws EntityNotFoundException {
        return jdbc.query("SELECT * FROM istilah_tutur WHERE id = ?", MAPPER, id)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Istilah tutur dengan ID " + id + " tidak ditemukan"));
    }

    @Override
    public IstilahTutur update(IstilahTutur item) throws EntityNotFoundException {
        findById(item.getId());
        jdbc.update("UPDATE istilah_tutur SET istilah = ?, pilar = ?, arti = ?, keterangan = ?, sumber = ? WHERE id = ?",
                item.getIstilah(),
                item.getPilar().name(),
                item.getArti(),
                item.getKeterangan(),
                item.getSumber(),
                item.getId());
        return item;
    }

    @Override
    public void delete(Integer id) throws EntityNotFoundException {
        findById(id);
        jdbc.update("DELETE FROM istilah_tutur WHERE id = ?", id);
    }
}