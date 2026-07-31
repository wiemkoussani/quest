package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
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
public class AlertRepositoryImpl implements AlertRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private AlertRepository alertRepository;

  @SuppressWarnings("unchecked")
  @Override
  public ResultListWrapper<Alert> findAlertCustom(AlertFilter alertFilter, List<Long> companies,
      List<Long> funds,
      List<Long> types, Pageable pageable, boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Alert> query = criteriaBuilder.createQuery(Alert.class);
    query.distinct(true);
    Root<Alert> root = query.from(Alert.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (alertFilter.getEndDate() != null) {
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.get("endDate"),
          (Comparable) alertFilter.getEndDate()));
    }

    if (!funds.isEmpty()) {
      criteria.add(root.get("fund").in(funds));
      // Join<Alert, Fund> fund = root.join("fund");
      // criteria.add(fund.get("id").in(funds));
    }
    if (!types.isEmpty()) {
      criteria.add(root.get("type").in(types));
      // Join<Alert, Parameter> type = root.join("type");
      // criteria.add(type.get("id").in(types));
    }
    if (!companies.isEmpty()) {
      criteria.add(root.get("company").in(companies));
      // Join<Alert, Company> deal = root.join("deal");
      // criteria.add(deal.get("company").in(companies));
      // Join<Alert, Company> companiesResult = root.join("deal")
      // .join("company");
      // criteria.add(companiesResult.get("id").in(companies));
    }
    if (alertFilter.getStartDate() != null) {
      criteria.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startDate"),
          (Comparable) alertFilter.getStartDate()));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("startDate")));
    TypedQuery<Alert> typedQuery = entityManager.createQuery(query);
    List<Long> ids = new ArrayList<Long>();
    List<Alert> alerts = new ArrayList<Alert>();
    for (Alert alert : typedQuery.getResultList()) {
      if (!ids.contains(alert.getId())) {
        ids.add(alert.getId());
        alerts.add(alert);
      }
    }
    Long count = Long.valueOf(alerts.size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
      ids = new ArrayList<Long>();
      alerts = new ArrayList<Alert>();
      for (Alert alert : typedQuery.getResultList()) {
        if (!ids.contains(alert.getId())) {
          ids.add(alert.getId());
          alerts.add(alert);
        }
      }
    }
    return new ResultListWrapper<Alert>(count, alerts);
  }

  @Override
  public Page getRemovedAlerts(int page, int itemPerPage) {
    List<Revision<Integer, Alert>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);

    final AuditQuery countQuery = auditReader.createQuery()
        .forRevisionsOfEntity(Alert.class, false, true)
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .addProjection(AuditEntity.id().count());

    long totalCount = (long) countQuery.getSingleResult();

    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Alert.class, false, true)
        .addOrder(AuditEntity.revisionNumber().desc())
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setFirstResult(itemPerPage * (page - 1))
        .setMaxResults(itemPerPage);

    List queryResultList = query.getResultList();

    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Alert alert = (Alert) obj[0];
      revisions.add(alertRepository.findRevision(alert.getId(), ri.getId()).get());

    }
    return new PageImpl<>(revisions, PageRequest.of(page - 1, itemPerPage), totalCount);

  }

}
