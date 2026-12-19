package org.delcom.ifs25035springboottuturtoba.domain.repository;

import java.util.Comparator;
import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;

public interface IRulePartuturanRepository extends IRepository<RulePartuturan, String> {

    RulePartuturan save(RulePartuturan rule);

    default List<RulePartuturan> findByKondisi(String kodeKondisi) {
        return findBy(r -> NamaMarga.sama(r.kodeKondisi(), kodeKondisi));
    }

    /** Semua rule, dari prioritas terkecil (dicoba paling dulu). */
    default List<RulePartuturan> findAllUrutPrioritas() {
        return findAll().stream()
                .sorted(Comparator.comparingInt(RulePartuturan::prioritas))
                .toList();
    }
}