package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class ExitStartedSpecification implements FilterSpecification<ExitOutlook> {

  public ExitStartedSpecification() {
  }

  @Override
  public Predicate toFilterPredicate(Root<ExitOutlook> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<Predicate>();

    predicateList.add(builder.equal(root.get("deal").get("company").get("dynamicCompanyStatus"),
        com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.IN_PORTFOLIO));

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
