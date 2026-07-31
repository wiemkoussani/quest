package com.africinvest.erp.repository.financial;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.financial.FinancialBanking;
import com.africinvest.erp.domain.financial.FinancialClassic;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class FinancialClassicRepositoryImpl implements FinancialClassicRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public List<FinancialClassic> findFinancialClassicCustom(List<Long> sectors, List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years, List<String> quarter) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<FinancialClassic> query = criteriaBuilder.createQuery(FinancialClassic.class);
    query.distinct(true);
    Root<FinancialClassic> root = query.from(FinancialClassic.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!quarter.isEmpty()) {
      Join<FinancialClassic, Parameter> type = root.join("financialType");
      criteria.add(type.get("value").in(quarter));
    }
    if (!sectors.isEmpty()) {
      Join<FinancialClassic, Company> company = root.join("company");
      Join<Company, GICS> sector = company.join("sectors");
      criteria.add(sector.get("id").in(sectors));
    }
    if (!countries.isEmpty()) {
      Join<FinancialClassic, Company> company = root.join("company");
      Join<Company, Location> region = company.join("country");
      criteria.add(region.get("id").in(countries));
    }
    if (!companies.isEmpty()) {
      Join<FinancialClassic, Company> company = root.join("company");
      criteria.add(company.get("id").in(companies));
    }
    if (!funds.isEmpty()) {
      Join<FinancialBanking, Company> company = root.join("company");
      Join<Company, Deal> deal = company.join("deals");
      Join<Deal, InvestmentEntity> invest = deal.join("firstInvestment");
      Join<InvestmentEntity, Fund> fund = invest.join("investmentEntity");
      criteria.add(fund.get("id").in(funds));
    }
    if (!years.isEmpty()) {
      criteria.add(root.get("year").in(years));
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<FinancialClassic> typedQuery = entityManager.createQuery(query);
    return typedQuery.getResultList();
  }

}
