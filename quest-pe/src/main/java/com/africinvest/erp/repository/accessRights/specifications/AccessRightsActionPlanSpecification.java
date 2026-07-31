package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsActionPlanSpecification implements Specification<ESGActionPlan> {

  private AccessRightsDealSpecification accessRightsDealSpecification;
  private DealSpecification dealSpecification;
  private InPortfolioDealSpecification inPortfolioSpecification;

  @Override
  public Predicate toPredicate(Root<ESGActionPlan> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  private Predicate toCustomPredicate(Root<ESGActionPlan> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    if (dealSpecification != null) {
      Subquery<Long> dealSubquery = query.subquery(Long.class);
      Root<Deal> dealRoot = dealSubquery.from(Deal.class);
      Predicate dealPredicate = dealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate accessRightsDealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate InPortfolioPredicate = inPortfolioSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      dealSubquery.select(dealRoot.get("company").get("id"))
          .where(builder.and(builder.or(dealPredicate, InPortfolioPredicate), accessRightsDealPredicate));
      Predicate accessRights = root.get("company").get("id").in(dealSubquery);
      return accessRights;
    }

    return builder.and();

  }
}
