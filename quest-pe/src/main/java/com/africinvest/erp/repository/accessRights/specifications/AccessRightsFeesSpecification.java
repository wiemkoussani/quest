package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fees.Fees;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsFeesSpecification implements Specification<Fees> {

  private AccessRightsDealSpecification accessRightsDealSpecification;


  @Override
  public Predicate toPredicate(Root<Fees> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  private Predicate toCustomPredicate(Root<Fees> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> dealSubquery = query.subquery(Long.class);
    Root<Deal> dealRoot = dealSubquery.from(Deal.class);
    Predicate dealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
    dealSubquery.select(dealRoot.get("id")).where(dealPredicate);
    return root.get("deal").get("id").in(dealSubquery);

  }
}
