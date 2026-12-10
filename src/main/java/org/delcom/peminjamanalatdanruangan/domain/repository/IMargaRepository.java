package org.delcom.peminjamanalatdanruangan.domain.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.Marga;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface IMargaRepository extends IRepository<Marga, String> {

    Marga save(Marga marga);

    /** Mencari marga lewat nama (juga nama sebelum kurung atau isi kurung untuk marga puncak). */
    default Optional<Marga> findByNama(String nama) {
        return findBy(m -> m.punyaNama(nama)).stream().findFirst();
    }

    /** Keturunan langsung (anak) dari sebuah marga. */
    default List<Marga> findAnak(String idMarga) {
        return findBy(m -> idMarga != null && idMarga.equals(m.parentId()));
    }

    /** Marga yang namanya mengandung kata kunci. Kata kunci kosong berarti semua marga. */
    default List<Marga> cari(String kata) {
        if (kata == null || kata.isBlank()) {
            return findAll();
        }
        String k = kata.trim().toLowerCase(Locale.ROOT);
        return findBy(m -> m.nama().toLowerCase(Locale.ROOT).contains(k));
    }
}