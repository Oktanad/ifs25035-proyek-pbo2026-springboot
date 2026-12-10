package org.delcom.peminjamanalatdanruangan.domain.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.Rumpun;

import java.util.List;

public interface IRumpunRepository extends IRepository<Rumpun, Integer> {

    Rumpun save(Rumpun rumpun);

    /** Semua simpul yang induknya bernama tertentu (keturunan langsung). */
    default List<Rumpun> findByInduk(String namaInduk) {
        if (namaInduk == null) {
            return List.of();
        }
        return findBy(r -> r.getInduk() != null && r.getInduk().equalsIgnoreCase(namaInduk.trim()));
    }
}