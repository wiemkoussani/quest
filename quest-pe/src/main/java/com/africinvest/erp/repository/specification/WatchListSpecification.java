package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealLifeCycle;
import com.africinvest.erp.domain.deal.DealStatus;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class WatchListSpecification implements FilterSpecification<Deal> {

  public WatchListSpecification() {
  }

  @Override
  public Predicate toFilterPredicate(Root<Deal> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> watchListPredicateList = new ArrayList<>();
    watchListPredicateList.add(builder.equal(
        root.<Company, Deal>join("company", JoinType.INNER).get("monitoringCategory")
            .<String>get("value"),
        "Watch List"));
    Join<Deal, InvestmentTypeParameter> investmentTypeParameterJoin = root.join(
        "investmentTypeParameter", JoinType.LEFT);
    watchListPredicateList.add(builder.notEqual(investmentTypeParameterJoin.get("investmentType"),
        DealTypeEnum.FOLLOWONINV));
    Join<Deal, DealLifeCycle> workflowJoin = root.join("workflow", JoinType.LEFT);
    Join<DealLifeCycle, DealStatus> dealStatus = workflowJoin.join("currentStatus");
    watchListPredicateList.add(builder.equal(dealStatus.get("name"), DealStatusEnum.IN_PORTFOLIO));
    return builder.and(watchListPredicateList.toArray(new Predicate[0]));
  }
}
