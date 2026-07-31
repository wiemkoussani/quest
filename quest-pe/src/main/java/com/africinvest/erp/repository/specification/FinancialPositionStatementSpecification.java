package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class FinancialPositionStatementSpecification implements
    FilterSpecification<FinancialPositionStatement> {

  List<Long> funds;

  public FinancialPositionStatementSpecification(List<Long> funds) {
    this.funds = funds;
  }

  @Override
  public Predicate toFilterPredicate(Root<FinancialPositionStatement> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (!funds.isEmpty()) {
      Join<Fund, FinancialPositionStatement> fund = root.join("fund", JoinType.LEFT);
      predicateList.add(fund.get("id").in(funds));
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
