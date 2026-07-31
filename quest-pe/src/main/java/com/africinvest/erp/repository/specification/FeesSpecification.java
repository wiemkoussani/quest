package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class FeesSpecification implements FilterSpecification<Fees> {

  FeesFilterDto filter;
  List<Long> funds;
  List<Long> companies;
  List<Long> advisors;
  List<String> classifications;


  public FeesSpecification(FeesFilterDto filter, List<Long> funds, List<Long> companies,
      List<Long> advisors,
      List<String> classifications) {
    this.filter = filter;
    this.funds = funds;
    this.companies = companies;
    this.advisors = advisors;
    this.classifications = classifications;
  }

  @Override
  public Predicate toFilterPredicate(Root<Fees> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (!funds.isEmpty()) {
      Join<Fees, Fund> fund = root.join("deal").join("firstInvestment").join("investmentEntity");
      predicateList.add(fund.get("id").in(funds));
    }
    if (!companies.isEmpty()) {
      Join<Fees, Deal> deals = root.join("deal");
      Join<Deal, Company> company = deals.join("company");
      predicateList.add(company.get("id").in(companies));
    }

    if (!advisors.isEmpty()) {
      Join<Fees, AfricinvestEntity> advisor = root.join("advisor");
      predicateList.add(advisor.get("id").in(advisors));
    }

    if (!classifications.isEmpty()) {
      Join<Fees, Parameter> classification = root.join("classification");
      predicateList.add(classification.get("value").in(classifications));
    }
    if (filter.getDealId() != null) {
      Join<Fees, Deal> deal = root.join("deal", JoinType.LEFT);
      predicateList.add(builder.equal(deal.get("id"), filter.getDealId()));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
