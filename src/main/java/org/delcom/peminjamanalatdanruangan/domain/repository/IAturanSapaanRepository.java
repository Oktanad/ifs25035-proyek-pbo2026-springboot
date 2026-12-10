package org.delcom.peminjamanalatdanruangan.domain.repository;

import org.delcom.peminjamanalatdanruangan.domain.entity.AturanSapaan;
import org.delcom.peminjamanalatdanruangan.domain.entity.JenisKelamin;

import java.util.List;

public interface IAturanSapaanRepository extends IRepository<AturanSapaan, Integer> {

    AturanSapaan save(AturanSapaan aturan);

    /** Aturan yang cocok untuk kombinasi jenis kelamin penutur dan lawan bicara. */
    default List<AturanSapaan> findByGender(JenisKelamin penutur, JenisKelamin lawan) {
        return findBy(a -> a.cocok(penutur, lawan));
    }
}