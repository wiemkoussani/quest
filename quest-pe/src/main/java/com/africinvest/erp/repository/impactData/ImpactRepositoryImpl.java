package com.africinvest.erp.repository.impactData;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.impactData.ImpactData;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.impactData.ImpactFilter;
import com.africinvest.erp.repository.commons.LocationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;

@SuppressWarnings("unused")
public class ImpactRepositoryImpl implements ImpactRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private LocationRepository locationRepo;

  @SuppressWarnings("unchecked")
  @Override
  public ResultListWrapper<ImpactData> findImpactCustom(ImpactFilter impactFilter,
      List<Long> locations,
      List<Long> funds, List<Long> companies, Pageable pageable, boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<ImpactData> query = criteriaBuilder.createQuery(ImpactData.class);
    query.distinct(true);
    Root<ImpactData> root = query.from(ImpactData.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!locations.isEmpty()) {
      Join<ImpactData, Location> countries = root.join("company").join("country");
      criteria.add(countries.get("id").in(locations));
    }
    if (!funds.isEmpty()) {
      Join<ImpactData, Company> company = root.join("company");
      Join<Company, Deal> deal = company.join("deals");
      Join<Deal, InvestmentEntity> invest = deal.join("firstInvestment");
      Join<InvestmentEntity, Fund> fund = invest.join("investmentEntity");
      criteria.add(fund.get("id").in(funds));
    }
    if (!companies.isEmpty()) {
      Join<ImpactData, Company> companiesResult = root.join("company");
      criteria.add(companiesResult.get("id").in(companies));
    }
    if (impactFilter.getFirstYear() != null) {
      criteria.add(
          criteriaBuilder.greaterThanOrEqualTo(root.get("year"),
              (Comparable) impactFilter.getFirstYear()));
    }
    if (impactFilter.getLastYear() != null) {
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.get("year"),
          (Comparable) impactFilter.getLastYear()));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<ImpactData> typedQuery = entityManager.createQuery(query);
    List<Long> ids = new ArrayList<Long>();
    List<ImpactData> impacts = new ArrayList<ImpactData>();
    for (ImpactData contact : typedQuery.getResultList()) {
      if (!ids.contains(contact.getId())) {
        ids.add(contact.getId());
        impacts.add(contact);
      }
    }
    Long count = Long.valueOf(impacts.size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
      ids = new ArrayList<Long>();
      impacts = new ArrayList<ImpactData>();
      for (ImpactData contact : typedQuery.getResultList()) {
        if (!ids.contains(contact.getId())) {
          ids.add(contact.getId());
          impacts.add(contact);
        }
      }
    }
    return new ResultListWrapper<ImpactData>(count, impacts);
  }

}
