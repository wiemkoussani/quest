package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class OtherCompanySpecification implements FilterSpecification<OtherCompany> {

  public OtherCompanySpecification() {
  }

  ;

  @Override
  public Predicate toFilterPredicate(Root<OtherCompany> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    predicateList.add(builder.equal(root.get("active"), true));

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
