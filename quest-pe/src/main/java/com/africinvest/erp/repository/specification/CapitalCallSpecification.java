package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.dto.fund.CapitalCallAndDistFilter;
import com.africinvest.erp.enumerations.InvestorCashflowTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CapitalCallSpecification implements FilterSpecification<CapitalCallAndDist> {

  CapitalCallAndDistFilter filter;
  java.util.List<Long> investors;
  List<Long> funds;
  List<Long> types;

  public CapitalCallSpecification(CapitalCallAndDistFilter filter, List<Long> investors,
      List<Long> funds,
      List<Long> types) {
    this.filter = filter;
    this.investors = investors;
    this.funds = funds;
    this.types = types;
  }

  @Override
  public Predicate toFilterPredicate(Root<CapitalCallAndDist> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {

    Subquery<Long> subqueryType = query.subquery(Long.class);
    Root<InvestorCashflowType> investorCashflowTypeRoot = subqueryType.from(
        InvestorCashflowType.class);
    subqueryType.select(investorCashflowTypeRoot.<Long>get("id"));
    subqueryType.where(builder.equal(investorCashflowTypeRoot.<InvestorCashflowTypeEnum>get("type"),
        InvestorCashflowTypeEnum.RESIDUAL_VALUE));

    Subquery<Date> subqueryDate = query.subquery(Date.class);
    Root<CapitalCallAndDist> rootSubquery = subqueryDate.from(CapitalCallAndDist.class);
    Expression<Date> max = builder.greatest(rootSubquery.<Date>get("date"));
    subqueryDate.select(max);
    subqueryDate.groupBy(rootSubquery.get("fund"), rootSubquery.get("investor"));
    subqueryDate.where(
        builder.and(builder.equal(rootSubquery.get("fund"), root.get("fund")),
            builder.equal(rootSubquery.get("investor"), root.get("investor"))),
        builder.in(rootSubquery.get("typeCashflow").get("id")).value(subqueryType));

    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (filter.getEndDate() != null) {
      predicateList.add(builder.lessThanOrEqualTo(root.<Date>get("date"), filter.getEndDate()));
    }
    if (filter.getStartDate() != null) {
      predicateList.add(
          builder.greaterThanOrEqualTo(root.<Date>get("date"), filter.getStartDate()));
    }

    if (!investors.isEmpty()) {
      predicateList.add(root.get("investor").get("id").in(investors));
    }
    if (!funds.isEmpty()) {
      predicateList.add(root.get("fund").get("id").in(funds));
    }
    if (!types.isEmpty()) {
      predicateList.add(root.get("typeCashflow").get("id").in(types));
    }

    if (filter.getLastResidualValue() != null) {
      Predicate entityNotHavingResudualType = builder
          .not(builder.in(root.get("typeCashflow").get("id")).value(subqueryType));
      Predicate entitywithResudualType = builder.in(root.get("typeCashflow").get("id"))
          .value(subqueryType);
      Predicate entityUpToDate = builder.in(root.<Date>get("date")).value(subqueryDate);
      Predicate entityHavingResudualTypeUpToDate = builder.and(entityUpToDate,
          entitywithResudualType);
      Predicate resultResudualFilter = builder.or(entityHavingResudualTypeUpToDate,
          entityNotHavingResudualType);
      predicateList.add(resultResudualFilter);
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
