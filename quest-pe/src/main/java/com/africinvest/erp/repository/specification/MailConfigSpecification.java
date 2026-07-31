package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class MailConfigSpecification implements FilterSpecification<MailConfiguration> {

  public MailConfigSpecification() {
  }

  @Override
  public Predicate toFilterPredicate(Root<MailConfiguration> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    return builder.and(predicateList.toArray(new Predicate[predicateList.size()]));
  }
}
