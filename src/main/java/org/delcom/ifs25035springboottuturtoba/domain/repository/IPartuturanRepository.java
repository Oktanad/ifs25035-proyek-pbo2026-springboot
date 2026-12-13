package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface IPartuturanRepository extends IRepository<Partuturan, String> {

    Partuturan save(Partuturan partuturan);

    default Optional<Partuturan> findByNama(String nama) {
        if (nama == null) {
            return Optional.empty();
        }
        return findBy(p -> p.namaPanggilan().equalsIgnoreCase(nama.trim())).stream().findFirst();
    }

    /** Istilah yang namanya mengandung kata kunci ("Tulang" juga menemukan "Tulang Naposo"). */
    default List<Partuturan> cari(String kata) {
        if (kata == null || kata.isBlank()) {
            return findAll();
        }
        String k = kata.trim().toLowerCase(Locale.ROOT);
        return findBy(p -> p.namaPanggilan().toLowerCase(Locale.ROOT).contains(k));
    }
}