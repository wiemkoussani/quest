package com.africinvest.erp.repository.esg;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;

@SuppressWarnings("unused")
public class ESGActionPlanRepositoryImpl implements ESGActionPlanRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private ESGActionPlanRepository esgActionPlanRepository;

  @Override
  public ResultListWrapper<ESGActionPlan> findESGActionPlanCustomFilter(List<Long> company,
      List<Long> funds,
      List<Long> severity, List<Long> completion, List<Long> locations, Pageable pageable) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<ESGActionPlan> query = criteriaBuilder.createQuery(ESGActionPlan.class);
    query.distinct(true);
    Root<ESGActionPlan> root = query.from(ESGActionPlan.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!company.isEmpty()) {
      Join<ESGActionPlan, Company> companies = root.join("company");
      criteria.add(companies.get("id").in(company));
    }
    if (!funds.isEmpty()) {
      Join<ESGActionPlan, Company> companies = root.join("company");
      Join<Company, Deal> deal = companies.join("deals");
      Join<Deal, InvestmentEntity> invest = deal.join("firstInvestment");
      Join<InvestmentEntity, Fund> fund = invest.join("investmentEntity");
      criteria.add(fund.get("id").in(funds));
    }
    if (!severity.isEmpty()) {
      Join<ESGActionPlan, Parameter> severities = root.join("severity");
      criteria.add(severities.get("id").in(severity));
    }
    if (!completion.isEmpty()) {
      Join<ESGActionPlan, Parameter> completions = root.join("completionIndicator");
      criteria.add(completions.get("id").in(completion));
    }
    if (!locations.isEmpty()) {
      Join<ESGActionPlan, Company> companies = root.join("company");
      Join<Company, Location> country = companies.join("country");
      criteria.add(country.get("id").in(locations));
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("plannedStartDate")));
    TypedQuery<ESGActionPlan> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    typedQuery.setMaxResults(pageable.getPageSize());
    typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    return new ResultListWrapper<ESGActionPlan>(count, typedQuery.getResultList());
  }

  @Override
  public Page getRemovedESGs(int page, int itemPerPage) {
    List<Revision<Integer, ESGActionPlan>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(ESGActionPlan.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      ESGActionPlan esgActionPlan = (ESGActionPlan) obj[0];
      revisions.add(esgActionPlanRepository.findRevision(esgActionPlan.getId(), ri.getId()).get());

    }

    final Page result;
    if (revisions == null || revisions.isEmpty()) {
      result = new PageImpl<>(new ArrayList<Revision>(), PageRequest.of(page, itemPerPage),
          queryResultList.size());
    } else {
      List<?> userSubList = revisions.subList(itemPerPage * (page),
          itemPerPage * (page + 1) > (revisions.size()) ? revisions.size()
              : itemPerPage * (page + 1));
      result = new PageImpl<>(userSubList, PageRequest.of(page, itemPerPage), revisions.size());
    }
    return result;
  }

  public List findCompanyActionPlanPageAtSpecificRevision(Long companyId, PageRequest page,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(ESGActionPlan.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("company_id").eq(companyId)))
        .setFirstResult((int) page.getOffset()).
        setMaxResults(page.getPageSize())
        .getResultList();
  }

  public Long countCompanyActionPlansAtSpecificRevision(Long companyId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(ESGActionPlan.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("company_id").eq(companyId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }
}
