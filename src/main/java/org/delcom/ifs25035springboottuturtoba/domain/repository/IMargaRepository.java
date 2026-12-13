package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface IMargaRepository extends IRepository<Marga, String> {

    Marga save(Marga marga);

    /** Mencari marga lewat nama lengkap atau nama sebelum kurung. */
    default Optional<Marga> findByNama(String nama) {
        return findBy(m -> m.punyaNama(nama)).stream().findFirst();
    }

    /** Semua marga dalam satu rumpun (nama rumpun persis seperti di kolom rumpun_utama). */
    default List<Marga> findByRumpun(String rumpunUtama) {
        return findBy(m -> m.rumpunUtama().equalsIgnoreCase(rumpunUtama == null ? "" : rumpunUtama.trim()));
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