package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.repository.commons.FilterSpecification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class ThirdPartyConfigurationSpecification implements FilterSpecification<ThirdPartyConfiguration> {

    String provider;

    public ThirdPartyConfigurationSpecification(String provider) {
        this.provider = provider;
    }

    @Override
    public Predicate toFilterPredicate(Root<ThirdPartyConfiguration> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
        List<Predicate> predicateList = new ArrayList<>();
        if (provider != null ) {
            predicateList.add(builder.equal(root.get("provider"),provider));
        }
        return builder.and(predicateList.toArray(new Predicate[predicateList.size()]));
    }
}
