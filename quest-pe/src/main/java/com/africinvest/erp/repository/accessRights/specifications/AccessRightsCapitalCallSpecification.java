package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsCapitalCallSpecification implements Specification<CapitalCallAndDist> {

  private AccessRightsFundSpecification accessRightsFundSpecification;

  @Override
  public Predicate toPredicate(Root<CapitalCallAndDist> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  private Predicate toCustomPredicate(Root<CapitalCallAndDist> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
      Predicate accessRights = root.get("fund").get("id").in(fundSubquery);
      return accessRights;
    }
    return builder.and();
  }
}
