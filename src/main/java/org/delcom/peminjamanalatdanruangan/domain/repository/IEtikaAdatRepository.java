package org.delcom.peminjamanalatdanruangan.domain.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.EtikaAdat;
import org.delcom.peminjamanalatdanruangan.domain.entity.KategoriEtika;

import java.util.List;

public interface IEtikaAdatRepository extends IRepository<EtikaAdat, Integer> {

    EtikaAdat save(EtikaAdat etika);

    default List<EtikaAdat> findByKategori(KategoriEtika kategori) {
        return findBy(e -> e.getKategori() == kategori);
    }
}