package org.delcom.ifs25035springboottuturtoba.domain.repository;

import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;

import java.util.Comparator;
import java.util.List;

public interface IRulePartuturanRepository extends IRepository<RulePartuturan, String> {

    RulePartuturan save(RulePartuturan rule);

    default List<RulePartuturan> findByKondisi(String kodeKondisi) {
        return findBy(r -> r.kodeKondisi().equalsIgnoreCase(kodeKondisi));
    }

    /** Semua rule, urut dari prioritas terkecil (dicoba paling dulu). */
    default List<RulePartuturan> findAllUrutPrioritas() {
        return findAll().stream()
                .sorted(Comparator.comparingInt(RulePartuturan::prioritas))
                .toList();
    }
}