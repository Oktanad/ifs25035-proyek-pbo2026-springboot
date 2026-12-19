package org.delcom.ifs25035springboottuturtoba.domain.repository;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;

public interface IPartuturanRepository extends IRepository<Partuturan, String> {

    Partuturan save(Partuturan partuturan);

    default Optional<Partuturan> findByNama(String nama) {
        return findBy(p -> NamaMarga.sama(p.namaPanggilan(), nama)).stream().findFirst();
    }

    /** "Tulang" juga menemukan "Tulang Naposo". Kata kunci kosong berarti semua. */
    default List<Partuturan> cari(String kata) {
        if (NamaMarga.kosong(kata)) {
            return findAll();
        }
        return findBy(p -> NamaMarga.mengandung(p.namaPanggilan(), kata));
    }
}