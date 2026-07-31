package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.ValuationHistory;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsValuationSpecification implements Specification<ValuationHistory> {

  private AccessRightsFundSpecification accessRightsFundSpecification;

  @Override
  public Predicate toPredicate(Root<ValuationHistory> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  private Predicate toCustomPredicate(Root<ValuationHistory> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
      Predicate accessRightsPredicate = root.get("fund").get("id").in(fundSubquery);
      return accessRightsPredicate;
    } else {
      return builder.and();
    }
  }
}
