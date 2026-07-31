package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.impactData.ImpactBanking;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class ImpactBankingRepositoryImpl implements ImpactBankingRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public List<ImpactBanking> findImpactDataBankingCustom(List<Long> sectors, List<Long> countries,
      List<Long> companies, List<Long> funds, List<Integer> years) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<ImpactBanking> query = criteriaBuilder.createQuery(ImpactBanking.class);
    query.distinct(true);
    Root<ImpactBanking> root = query.from(ImpactBanking.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!sectors.isEmpty()) {
      Join<ImpactBanking, Company> company = root.join("company");
      Join<Company, GICS> sector = company.join("sectors");
      criteria.add(sector.get("id").in(sectors));
    }
    if (!countries.isEmpty()) {
      Join<ImpactBanking, Company> company = root.join("company");
      Join<Company, Location> region = company.join("country");
      criteria.add(region.get("id").in(countries));
    }
    if (!companies.isEmpty()) {
      Join<ImpactBanking, Company> company = root.join("company");
      criteria.add(company.get("id").in(companies));
    }
    if (!funds.isEmpty()) {
      Join<ImpactBanking, Company> company = root.join("company");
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
    TypedQuery<ImpactBanking> typedQuery = entityManager.createQuery(query);
    List<ImpactBanking> list = typedQuery.getResultList();
    return list;
  }

}
