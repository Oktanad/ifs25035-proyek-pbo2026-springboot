package org.delcom.ifs25035springboottuturtoba.domain.repository;

import java.util.List;
import java.util.Optional;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;

public interface IPadanRepository extends IRepository<Padan, String> {

    Padan save(Padan padan);

    default List<Padan> findByMarga(String marga) {
        return findBy(p -> p.melibatkan(marga));
    }

    /** Padan yang menghubungkan dua marga; urutan tidak berpengaruh. */
    default Optional<Padan> findPasangan(String margaX, String margaY) {
        return findBy(p -> p.pasanganDari(margaX)
                .filter(lawan -> lawan.equalsIgnoreCase(margaY == null ? "" : margaY.trim()))
                .isPresent())
                .stream()
                .findFirst();
    }
}