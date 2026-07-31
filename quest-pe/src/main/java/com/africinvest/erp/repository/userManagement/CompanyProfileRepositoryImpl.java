package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

@SuppressWarnings("unused")
public class CompanyProfileRepositoryImpl implements CompanyProfileRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public ResultListWrapper<CompanyProfile> findProfileByCompany(List<Long> locations,
      List<Long> officesInCharge,
      List<Long> sectors, List<Long> funds) {
    // Session session = entityManager.unwrap(Session.class);
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<CompanyProfile> query = criteriaBuilder.createQuery(CompanyProfile.class);
    query.distinct(true);
    Root<CompanyProfile> root = query.from(CompanyProfile.class);
    List<Predicate> criteria = new ArrayList<>();

    if (!officesInCharge.isEmpty()) {
      Join<CompanyProfile, Office> officeInCharge = root.join("office");
      criteria.add(officeInCharge.get("id").in(officesInCharge));
    }

    if (!locations.isEmpty()) {
      Join<CompanyProfile, Location> location = root.join("countries");
      criteria.add(location.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<CompanyProfile, GICS> sector = root.join("sectors");
      // Join<GICSParticipation, GICS> sector = gicsParticipation.join("sector");
      criteria.add(sector.get("id").in(sectors));
    }

    if (!funds.isEmpty()) {
      Join<CompanyProfile, Fund> profileFunds = root.join("funds");
      criteria.add(profileFunds.get("id").in(funds));
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<CompanyProfile> typedQuery = entityManager.createQuery(query);
    Long count = (long) typedQuery.getResultList().size();
    return new ResultListWrapper<>(count, typedQuery.getResultList());
  }

}
