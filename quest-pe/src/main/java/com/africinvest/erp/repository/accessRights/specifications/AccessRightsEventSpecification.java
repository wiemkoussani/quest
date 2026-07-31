package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.fund.Event;
import com.africinvest.erp.domain.fund.Fund;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsEventSpecification implements Specification<Event> {

  AccessRightsFundSpecification accessRightsFundSpecification;

  @Override
  public Predicate toPredicate(Root<Event> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  private Predicate toCustomPredicate(Root<Event> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);

      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);

      Predicate accessRightsPredicate = root.join("funds", JoinType.LEFT).get("id").in(fundSubquery);

      Predicate noFundsPredicate = builder.isEmpty(root.get("funds"));

      return builder.or(accessRightsPredicate, noFundsPredicate);
    }
    return builder.and();

  }
}
