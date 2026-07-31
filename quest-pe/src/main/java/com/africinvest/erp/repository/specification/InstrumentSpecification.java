package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class InstrumentSpecification implements FilterSpecification<InstrumentInfo> {

    List<Long> companiesIds;


    public InstrumentSpecification(List<Long> companiesIds) {
        this.companiesIds = companiesIds;
    }

    @Override
    public Predicate toFilterPredicate(Root<InstrumentInfo> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        List<Predicate> predicateList = new ArrayList<Predicate>();

        if (companiesIds != null && !companiesIds.isEmpty()) {
            var predicate = root.join("company", JoinType.LEFT).get("id").in(companiesIds);
            predicateList.add(predicate);
        }

        return builder.and(predicateList.toArray(new Predicate[predicateList.size()]));
    }
}
