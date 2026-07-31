package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.domain.parameter.InvestementCashflowType;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import com.africinvest.erp.enumerations.InvestmentScopeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FundCashflowSpecification implements FilterSpecification<FundCashflow> {

  private List<Long> funds;
  private List<Long> subFunds;
  private List<InvestementCashflowType> transactionNature;
  private List<Long> companies;
  private Date startDate;
  private Date endDate;
  private Boolean lastValuation;
  private Boolean isValuation;
  private boolean includeValuation;
  private List<Long> instruments;
  private List<InstrumentTypeEnum> instrumentTypes;
  private List<InvestmentScopeEnum> investmentScopes;


  @Override
  public Predicate toFilterPredicate(Root<FundCashflow> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    Subquery<Long> subqueryType = query.subquery(Long.class);
    Root<InvestementCashflowType> investorCashflowTypeRoot = subqueryType.from(
        InvestementCashflowType.class);
    subqueryType.select(investorCashflowTypeRoot.<Long>get("id"));
    subqueryType.where(
        builder.and(builder.equal(investorCashflowTypeRoot.<InvestementCashflowType>get("type"),
            CashflowTypeEnum.VALUATION)),
        builder.equal(investorCashflowTypeRoot.get("active"), builder.literal(true)));

    Subquery<Date> subqueryDate = query.subquery(Date.class);
    Root<FundCashflow> rootSubquery = subqueryDate.from(FundCashflow.class);
    Expression<Date> max = builder.greatest(rootSubquery.<Date>get("date"));
    subqueryDate.select(max);
    subqueryDate.groupBy(rootSubquery.get("fund"), rootSubquery.get("company"));
    subqueryDate.where(
        builder.and(builder.equal(rootSubquery.get("fund"), root.get("fund")),
            builder.equal(rootSubquery.get("company"), root.get("company"))),
        builder.in(rootSubquery.get("transactionNature").get("id")).value(subqueryType));

    if (!funds.isEmpty()) {
      Join<FundCashflow, Fund> fund = root.join("fund");
      predicateList.add(fund.get("id").in(funds));
    }
    if (!subFunds.isEmpty()) {
      Join<FundCashflow, SubFund> subFund = root.join("subFund");
      predicateList.add(subFund.get("id").in(subFunds));
    }
    if (!companies.isEmpty()) {
      Join<FundCashflow, Company> company = root.join("company");
      predicateList.add(company.get("id").in(companies));
    }
    if (!transactionNature.isEmpty()) {
      Join<FundCashflow, InvestementCashflowType> transaction = root.join("transactionNature");
      List<Long> transactionNatureIds = transactionNature.stream().map(InvestementCashflowType::getId).toList();
      predicateList.add(transaction.get("id").in(transactionNatureIds));
    }
    if (investmentScopes!=null && !investmentScopes.isEmpty()) {
      predicateList.add(root.get("investmentScope").in(investmentScopes));
    }
    if (!instruments.isEmpty() || !instrumentTypes.isEmpty()) {
      Join<FundCashflow, InstrumentInfo> instrument = root.join("instrument");
      if (!instruments.isEmpty()) {
        predicateList.add(instrument.get("id").in(instruments));
      }
      if (!instrumentTypes.isEmpty()) {
        predicateList.add(instrument.get("instrumentType").in(instrumentTypes));
      }
    }
    if (startDate != null) {
      predicateList.add(builder.greaterThanOrEqualTo(root.<Date>get("date"), startDate));
    }
    if (endDate != null) {
      predicateList.add(builder.lessThanOrEqualTo(root.<Date>get("date"), endDate));
    }
    if (isValuation != null && isValuation) {
      predicateList.add(builder.in(root.get("transactionNature").get("id")).value(subqueryType));
    } else if (!includeValuation) {
      predicateList.add(
          builder.not(builder.in(root.get("transactionNature").get("id")).value(subqueryType)));
    }

    if (lastValuation != null && lastValuation) {
      Predicate entityNotHavingValuationType = builder
          .not(builder.in(root.get("transactionNature").get("id")).value(subqueryType));
      Predicate entitywithValuationType = builder.in(root.get("transactionNature").get("id"))
          .value(subqueryType);
      Predicate entityUpToDate = builder.in(root.<Date>get("date")).value(subqueryDate);
      Predicate entityHavingValuationTypeUpToDate = builder.and(entityUpToDate,
          entitywithValuationType);
      Predicate resultValuationFilter;
      if (!isValuation) {
        resultValuationFilter = builder.or(entityHavingValuationTypeUpToDate,
            entityNotHavingValuationType);
      } else {
        resultValuationFilter = entityHavingValuationTypeUpToDate;
      }
      predicateList.add(resultValuationFilter);
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
