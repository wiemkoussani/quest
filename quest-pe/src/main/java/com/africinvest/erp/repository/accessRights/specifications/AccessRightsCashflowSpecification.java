package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsCashflowSpecification implements Specification<FundCashflow> {

  private AccessRightsFundSpecification accessRightsFundSpecification;
  private AccessRightsDealSpecification accessRightsDealSpecification;
  private DealSpecification dealSpecification;
  private InPortfolioDealSpecification inPortfolioDealSpecification;

  @Override
  public Predicate toPredicate(Root<FundCashflow> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  public Predicate toCustomPredicate(Root<FundCashflow> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Predicate accessRights = null;

    if (accessRightsDealSpecification != null) {
      Subquery<Long> dealSubquery = query.subquery(Long.class);
      Root<Deal> dealRoot = dealSubquery.from(Deal.class);
      Predicate dealPredicate = dealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate inPortfolioDealPredicate = inPortfolioDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate accessRightsDealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      dealSubquery.select(dealRoot.get("id"))
          .where(builder.and(builder.or(dealPredicate, inPortfolioDealPredicate), accessRightsDealPredicate));
      accessRights = root.get("deal").get("id").in(dealSubquery);
    }

    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
      if (accessRights != null) {
        accessRights = builder.or(accessRights, root.get("fund").get("id").in(fundSubquery));
      } else {
        accessRights = root.get("fund").get("id").in(fundSubquery);
      }
    }
    if (accessRights == null) {
      accessRights = builder.and();
    }
    return accessRights;
  }
}
