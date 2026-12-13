package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;

import java.util.Optional;

public interface IRumpunRepository extends IRepository<Rumpun, String> {

    Rumpun save(Rumpun rumpun);

    /** Mencari rumpun dari teks kolom rumpun_utama pada data marga. */
    default Optional<Rumpun> findByTeks(String teks) {
        return findBy(r -> r.cocok(teks)).stream().findFirst();
    }
}