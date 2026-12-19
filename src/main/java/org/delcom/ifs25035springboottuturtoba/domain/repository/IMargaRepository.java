package org.delcom.ifs25035springboottuturtoba.domain.repository;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;

public interface IMargaRepository extends IRepository<Marga, String> {

    Marga save(Marga marga);

    /** Mencari lewat nama lengkap atau nama sebelum kurung. */
    default Optional<Marga> findByNama(String nama) {
        return findBy(m -> m.punyaNama(nama)).stream().findFirst();
    }

    default List<Marga> findByRumpun(String rumpunUtama) {
        return findBy(m -> NamaMarga.sama(m.rumpunUtama(), rumpunUtama));
    }

    /** Kata kunci kosong berarti semua marga. */
    default List<Marga> cari(String kata) {
        if (NamaMarga.kosong(kata)) {
            return findAll();
        }
        return findBy(m -> NamaMarga.mengandung(m.nama(), kata));
    }
}