package org.delcom.peminjamanalatdanruangan.adapter.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.AturanSapaan;
import org.delcom.peminjamanalatdanruangan.domain.entity.PilarDalihan;
import org.delcom.peminjamanalatdanruangan.domain.entity.SyaratGender;
import org.delcom.peminjamanalatdanruangan.domain.exception.EntityNotFoundException;
import org.delcom.peminjamanalatdanruangan.domain.repository.IAturanSapaanRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.List;

public class JdbcAturanSapaanRepository implements IAturanSapaanRepository {

    private static final RowMapper<AturanSapaan> MAPPER = (rs, n) -> new AturanSapaan(
            rs.getInt("id"),
            rs.getString("kondisi"),
            SyaratGender.valueOf(rs.getString("penutur")),
            SyaratGender.valueOf(rs.getString("lawan_bicara")),
            rs.getString("sapaan"),
            PilarDalihan.valueOf(rs.getString("pilar")));

    private final JdbcTemplate jdbc;

    public JdbcAturanSapaanRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public AturanSapaan save(AturanSapaan item) {
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO aturan_sapaan (kondisi, penutur, lawan_bicara, sapaan, pilar) VALUES (?,?,?,?,?)",
                item.getKondisi(),
                item.getPenutur().name(),
                item.getLawanBicara().name(),
                item.getSapaan(),
                item.getPilar().name());
        item.setId(id);
        return item;
    }

    @Override
    public List<AturanSapaan> findAll() {
        return jdbc.query("SELECT * FROM aturan_sapaan ORDER BY id", MAPPER);
    }

    @Override
    public AturanSapaan findById(Integer id) throws EntityNotFoundException {
        return jdbc.query("SELECT * FROM aturan_sapaan WHERE id = ?", MAPPER, id)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aturan sapaan dengan ID " + id + " tidak ditemukan"));
    }

    @Override
    public AturanSapaan update(AturanSapaan item) throws EntityNotFoundException {
        findById(item.getId());
        jdbc.update("UPDATE aturan_sapaan SET kondisi = ?, penutur = ?, lawan_bicara = ?, sapaan = ?, pilar = ? WHERE id = ?",
                item.getKondisi(),
                item.getPenutur().name(),
                item.getLawanBicara().name(),
                item.getSapaan(),
                item.getPilar().name(),
                item.getId());
        return item;
    }

    @Override
    public void delete(Integer id) throws EntityNotFoundException {
        findById(id);
        jdbc.update("DELETE FROM aturan_sapaan WHERE id = ?", id);
    }
}