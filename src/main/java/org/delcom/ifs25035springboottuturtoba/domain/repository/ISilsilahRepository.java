package org.delcom.ifs25035springboottuturtoba.domain.repository;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;

public interface ISilsilahRepository extends IRepository<Silsilah, String> {

    Silsilah save(Silsilah silsilah);

    default List<Silsilah> cari(String kata) {
        if (NamaMarga.kosong(kata)) {
            return findAll();
        }
        return findBy(s -> NamaMarga.mengandung(s.nama(), kata));
    }

    default List<Silsilah> findByRumpun(String rumpunUtama) {
        return findBy(s -> NamaMarga.sama(s.rumpunUtama(), rumpunUtama));
    }

    /** Baris silsilah milik sebuah marga: nama lengkap sama, atau nama dasar dan rumpun sama. */
    default Optional<Silsilah> findUntukMarga(Marga marga) {
        return findBy(s -> NamaMarga.sama(s.nama(), marga.nama())).stream().findFirst()
                .or(() -> findBy(s -> NamaMarga.sama(s.namaDasar(), marga.namaDasar())
                        && NamaMarga.sama(s.rumpunUtama(), marga.rumpunUtama())).stream().findFirst());
    }
}