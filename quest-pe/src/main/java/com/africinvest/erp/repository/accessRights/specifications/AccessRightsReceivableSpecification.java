package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsReceivableSpecification implements Specification<Receivable> {

  private AccessRightsDealSpecification accessRightsDealSpecification;
  private DealSpecification dealSpecification;
  private InPortfolioDealSpecification inPortfolioDealSpecification;
  private AccessRightsFundSpecification accessRightsFundSpecification;

  @Override
  public Predicate toPredicate(Root<Receivable> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  private Predicate toCustomPredicate(Root<Receivable> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (dealSpecification != null) {
      Subquery<Long> dealSubquery = query.subquery(Long.class);
      Root<Deal> dealRoot = dealSubquery.from(Deal.class);
      Predicate dealPredicate = dealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      Predicate inPortfolioDealSpecificationCustomPredicate = inPortfolioDealSpecification.toCustomPredicate(dealRoot, dealSubquery,
          builder);
      Predicate accessRightsDealPredicate = accessRightsDealSpecification.toCustomPredicate(dealRoot, dealSubquery, builder);
      dealSubquery.select(dealRoot.get("id"))
          .where(builder.and(builder.or(dealPredicate, inPortfolioDealSpecificationCustomPredicate), accessRightsDealPredicate));
      Predicate accessRights = root.get("deal").get("id").in(dealSubquery);
      predicateList.add(accessRights);
    }
    if (accessRightsFundSpecification != null) {
      Subquery<Long> fundSubquery = query.subquery(Long.class);
      Root<Fund> fundRoot = fundSubquery.from(Fund.class);
      Predicate fundPredicate = accessRightsFundSpecification.toCustomPredicate(fundRoot, fundSubquery, builder);
      fundSubquery.select(fundRoot.get("id")).where(fundPredicate);
      Predicate accessRights = builder.or(root.get("beneficiary").get("id").in(fundSubquery),
          root.get("payer").get("id").in(fundSubquery));
      predicateList.add(accessRights);
    }

    if (predicateList.isEmpty()) {
      return builder.and();
    } else {
      return builder.or(predicateList.toArray(new Predicate[0]));
    }

  }

}
