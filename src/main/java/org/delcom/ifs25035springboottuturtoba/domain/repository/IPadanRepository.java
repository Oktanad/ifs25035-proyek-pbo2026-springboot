package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;

import java.util.List;
import java.util.Optional;

public interface IPadanRepository extends IRepository<Padan, String> {

    Padan save(Padan padan);

    /** Semua padan yang melibatkan marga tertentu. */
    default List<Padan> findByMarga(String marga) {
        return findBy(p -> p.melibatkan(marga));
    }

    /** Padan yang menghubungkan dua marga (urutan tidak berpengaruh), bila ada. */
    default Optional<Padan> findPasangan(String margaX, String margaY) {
        String y = margaY == null ? "" : margaY.trim();
        return findBy(p -> y.equalsIgnoreCase(p.pasanganDari(margaX))).stream().findFirst();
    }
}