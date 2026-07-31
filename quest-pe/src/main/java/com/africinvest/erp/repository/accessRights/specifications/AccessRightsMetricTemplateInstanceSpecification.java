package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

public class AccessRightsMetricTemplateInstanceSpecification implements Specification<MetricTemplateInstance> {

  AccessRightsDealSpecification accessRightsDealSpecificationImpactDataRelated;
  AccessRightsDealSpecification accessRightsDealSpecificationFinancialRelated;
  AccessRightsDealSpecification accessRightsDealSpecificationMetricsRelated;

  public AccessRightsMetricTemplateInstanceSpecification(AccessRightsDealSpecification accessRightsDealSpecificationImpactDataRelated,
      AccessRightsDealSpecification accessRightsDealSpecificationFinancialRelated,
      AccessRightsDealSpecification accessRightsDealSpecificationMetricsRelated) {
    this.accessRightsDealSpecificationImpactDataRelated = accessRightsDealSpecificationImpactDataRelated;
    this.accessRightsDealSpecificationFinancialRelated = accessRightsDealSpecificationFinancialRelated;
    this.accessRightsDealSpecificationMetricsRelated = accessRightsDealSpecificationMetricsRelated;
  }

  @Override
  public Predicate toPredicate(Root<MetricTemplateInstance> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  private Predicate toCustomPredicate(Root<MetricTemplateInstance> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> dealSubquery = query.subquery(Long.class);
    Root<Deal> dealRoot = dealSubquery.from(Deal.class);
    Predicate accessRightsDealPredicateMetricsRelated = accessRightsDealSpecificationMetricsRelated.toCustomPredicate(dealRoot,
        dealSubquery,
        builder);
    Predicate accessRightsDealPredicateImpactDataRelated = accessRightsDealSpecificationImpactDataRelated.toCustomPredicate(dealRoot,
        dealSubquery,
        builder);
    Predicate accessRightsDealPredicateFinancialRelated = accessRightsDealSpecificationFinancialRelated.toCustomPredicate(dealRoot,
        dealSubquery,
        builder);

    Predicate categoryImpactData = builder.equal(root.get("categoryParam").get("value"), "Impact Data");
    Predicate categoryFinancial = builder.equal(root.get("categoryParam").get("value"), "Financial");

    Predicate predicate = builder.or(builder.and(accessRightsDealPredicateImpactDataRelated, categoryImpactData),
        builder.and(accessRightsDealPredicateFinancialRelated, categoryFinancial),
        builder.and(accessRightsDealPredicateMetricsRelated));

    dealSubquery.select(dealRoot.get("company").get("id"))
        .where(predicate);
    Predicate accessRights = root.get("company").get("id").in(dealSubquery);
    return accessRights;

  }
}
