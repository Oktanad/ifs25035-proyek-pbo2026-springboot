package org.delcom.peminjamanalatdanruangan.domain.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.IstilahTutur;
import org.delcom.peminjamanalatdanruangan.domain.entity.PilarDalihan;

import java.util.List;
import java.util.Optional;

public interface IIstilahTuturRepository extends IRepository<IstilahTutur, Integer> {

    IstilahTutur save(IstilahTutur istilah);

    default List<IstilahTutur> findByPilar(PilarDalihan pilar) {
        return findBy(i -> i.getPilar() == pilar);
    }

    default Optional<IstilahTutur> findByIstilah(String istilah) {
        if (istilah == null) {
            return Optional.empty();
        }
        return findBy(i -> i.getIstilah().equalsIgnoreCase(istilah.trim())).stream().findFirst();
    }
}