package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.thirdParty.ExternalCalendar;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class ExternalCalendarSpecification implements FilterSpecification<ExternalCalendar> {

  String provider;

  public ExternalCalendarSpecification(String provider) {
    this.provider = provider;
  }

  @Override
  public Predicate toFilterPredicate(Root<ExternalCalendar> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (provider != null) {
      predicateList.add(builder.equal(root.get("provider"), provider));
    }

    return builder.and(predicateList.toArray(new Predicate[predicateList.size()]));
  }
}
