package com.africinvest.erp.repository.fees;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fees.Fees;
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
public class FeesRepositoryImpl implements FeesRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;
  @Autowired
  private FeesRepository feesRepository;

  @Override
  public ResultListWrapper<Fees> findFeesCustom(List<Long> funds, List<Long> companies,
      List<Long> advisors,
      List<String> classifications, Pageable pageable, boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Fees> query = criteriaBuilder.createQuery(Fees.class);
    query.distinct(true);
    Root<Fees> root = query.from(Fees.class);
    List<Predicate> predicates = new ArrayList<Predicate>();

    if (!funds.isEmpty()) {
      Join<Fees, Fund> fund = root.join("deal").join("firstInvestment").join("investmentEntity");
      predicates.add(fund.get("id").in(funds));
    }
    if (!companies.isEmpty()) {
      Join<Fees, Deal> deals = root.join("deal");
      Join<Deal, Company> company = deals.join("company");
      predicates.add(company.get("id").in(companies));

      // Join<Fees, Company> company = root.join("deal", JoinType.LEFT)
      // .join("company", JoinType.LEFT);
      // predicates.add(company.get("id").in(companies));
    }

    if (!advisors.isEmpty()) {
      Join<Fees, AfricinvestEntity> advisor = root.join("advisor");
      predicates.add(advisor.get("id").in(advisors));
    }

    if (!classifications.isEmpty()) {
      Join<Fees, Parameter> classification = root.join("classification");
      predicates.add(classification.get("value").in(classifications));
    }

    Predicate filter = criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
    List<Predicate> predicatesList = new ArrayList<Predicate>();
    predicatesList.add(filter);
    query.where(predicatesList.toArray(new Predicate[0]));
    TypedQuery<Fees> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<Fees>(count, typedQuery.getResultList());

  }

  @Override
  public Page getRemovedFees(int page, int itemPerPage) {
    List<Revision<Integer, Fees>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Fees.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Fees fees = (Fees) obj[0];
      revisions.add(feesRepository.findRevision(fees.getId(), ri.getId()).get());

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

  @Override
  public List findFeesAtSpecificRevision(Long dealId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(Fees.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("deal_id").eq(dealId)))
        .getResultList();
  }

  @Override
  public Long countFeesRevisions(Long dealId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.
        createQuery().
        forRevisionsOfEntity(Fees.class, false, true).
        add(AuditEntity.property("deal_id").eq(dealId))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

}
