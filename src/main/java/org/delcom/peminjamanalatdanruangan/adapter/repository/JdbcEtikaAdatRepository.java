package org.delcom.peminjamanalatdanruangan.adapter.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.EtikaAdat;
import org.delcom.peminjamanalatdanruangan.domain.entity.KategoriEtika;
import org.delcom.peminjamanalatdanruangan.domain.exception.EntityNotFoundException;
import org.delcom.peminjamanalatdanruangan.domain.repository.IEtikaAdatRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import javax.sql.DataSource;
import java.util.List;

public class JdbcEtikaAdatRepository implements IEtikaAdatRepository {

    private static final RowMapper<EtikaAdat> MAPPER = (rs, n) -> new EtikaAdat(
            rs.getInt("id"),
            KategoriEtika.valueOf(rs.getString("kategori")),
            rs.getString("judul"),
            rs.getString("isi"),
            rs.getString("sumber"));

    private final JdbcTemplate jdbc;

    public JdbcEtikaAdatRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public EtikaAdat save(EtikaAdat item) {
        int id = JdbcSupport.insert(jdbc,
                "INSERT INTO etika_adat (kategori, judul, isi, sumber) VALUES (?,?,?,?)",
                item.getKategori().name(),
                item.getJudul(),
                item.getIsi(),
                item.getSumber());
        item.setId(id);
        return item;
    }

    @Override
    public List<EtikaAdat> findAll() {
        return jdbc.query("SELECT * FROM etika_adat ORDER BY id", MAPPER);
    }

    @Override
    public EtikaAdat findById(Integer id) throws EntityNotFoundException {
        return jdbc.query("SELECT * FROM etika_adat WHERE id = ?", MAPPER, id)
                .stream().findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Etika adat dengan ID " + id + " tidak ditemukan"));
    }

    @Override
    public EtikaAdat update(EtikaAdat item) throws EntityNotFoundException {
        findById(item.getId());
        jdbc.update("UPDATE etika_adat SET kategori = ?, judul = ?, isi = ?, sumber = ? WHERE id = ?",
                item.getKategori().name(),
                item.getJudul(),
                item.getIsi(),
                item.getSumber(),
                item.getId());
        return item;
    }

    @Override
    public void delete(Integer id) throws EntityNotFoundException {
        findById(id);
        jdbc.update("DELETE FROM etika_adat WHERE id = ?", id);
    }
}