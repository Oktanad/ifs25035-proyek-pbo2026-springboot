package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface ISilsilahRepository extends IRepository<Silsilah, String> {

    Silsilah save(Silsilah silsilah);

    /** Silsilah yang namanya mengandung kata kunci. Kata kunci kosong berarti semua. */
    default List<Silsilah> cari(String kata) {
        if (kata == null || kata.isBlank()) {
            return findAll();
        }
        String k = kata.trim().toLowerCase(Locale.ROOT);
        return findBy(s -> s.nama().toLowerCase(Locale.ROOT).contains(k));
    }

    /** Semua marga dalam satu rumpun. */
    default List<Silsilah> findByRumpun(String rumpunUtama) {
        return findBy(s -> s.rumpunUtama().equalsIgnoreCase(rumpunUtama == null ? "" : rumpunUtama.trim()));
    }

    /**
     * Baris silsilah milik sebuah marga: nama lengkap yang sama, atau nama dasar yang sama
     * dengan rumpun yang sama ("Daulay (Borbor)" tidak dicocokkan dengan Daulay milik rumpun lain).
     */
    default Optional<Silsilah> findUntukMarga(Marga marga) {
        Optional<Silsilah> persis = findBy(s -> s.nama().equalsIgnoreCase(marga.nama())).stream().findFirst();
        if (persis.isPresent()) {
            return persis;
        }
        return findBy(s -> s.namaDasar().equalsIgnoreCase(marga.namaDasar())
                && s.rumpunUtama().equalsIgnoreCase(marga.rumpunUtama())).stream().findFirst();
    }
}