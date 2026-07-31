package com.africinvest.erp.repository.receivable;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import com.africinvest.utils.DateUtils;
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
public class ReceivableRepositoryImpl implements ReceivableRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private ReceivableRepository receivableRepository;


  @Override
  public ResultListWrapper<Receivable> findReceivableCustom(ReceivableFilterDto receivableFilter,
      List<Long> companies, List<Long> types, List<Long> funds, List<Long> countries,
      Pageable pageable,
      boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Receivable> query = criteriaBuilder.createQuery(Receivable.class);
    query.distinct(true);
    Root<Receivable> root = query.from(Receivable.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (receivableFilter.getInvoiceDate() != null) {
      criteria.add(criteriaBuilder.greaterThanOrEqualTo(root.get("invoiceDate"),
          (Comparable) DateUtils.setTimeToZero(receivableFilter.getInvoiceDate())));
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.get("invoiceDate"),
          (Comparable) DateUtils.setTimeToMidnight(receivableFilter.getInvoiceDate())));
    }
    if (!types.isEmpty()) {
      criteria.add(root.get("type").in(types));
      // Join<Receivable, Parameter> type = root.join("type");
      // criteria.add(type.get("id").in(types));
    }
    if (!countries.isEmpty()) {
      Join<Receivable, Location> country = root.join("deal").join("company");
      criteria.add(country.get("country").in(countries));
    }
    if (!funds.isEmpty()) {
      criteria.add(root.get("fund").in(funds));
      // Join<Receivable, Fund> fund = root.join("fund");
      // criteria.add(fund.get("id").in(funds));
    }
    if (!companies.isEmpty()) {
      criteria.add(root.get("company").in(companies));
      // Join<Receivable, Company> deal = root.join("deal");
      // criteria.add(deal.get("company").in(companies));
      // Join<Receivable, Company> companiesResult = root.join("deal")
      // .join("company");
      // criteria.add(companiesResult.get("id").in(companies));
    }
    if (receivableFilter.getPaymentDate() != null) {
      criteria.add(criteriaBuilder.greaterThanOrEqualTo(root.get("paymentDate"),
          (Comparable) DateUtils.setTimeToZero(receivableFilter.getPaymentDate())));
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.get("paymentDate"),
          (Comparable) DateUtils.setTimeToMidnight(receivableFilter.getPaymentDate())));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    // query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Receivable> typedQuery = entityManager.createQuery(query);
    List<Long> ids = new ArrayList<Long>();
    List<Receivable> receivables = new ArrayList<Receivable>();
    for (Receivable receivable : typedQuery.getResultList()) {
      if (!ids.contains(receivable.getId())) {
        ids.add(receivable.getId());
        receivables.add(receivable);
      }
    }
    Long count = Long.valueOf(receivables.size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
      ids = new ArrayList<Long>();
      receivables = new ArrayList<Receivable>();
      for (Receivable receivable : typedQuery.getResultList()) {
        if (!ids.contains(receivable.getId())) {
          ids.add(receivable.getId());
          receivables.add(receivable);
        }
      }
    }
    return new ResultListWrapper<Receivable>(count, receivables);
  }

  @Override
  public Page getRemovedReceivables(int page, int itemPerPage) {
    List<Revision<Integer, Receivable>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Receivable.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Receivable receivable = (Receivable) obj[0];
      revisions.add(receivableRepository.findRevision(receivable.getId(), ri.getId()).get());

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

  public List findCompanyReceivablesPageAtSpecificRevision(Long companyId,
      PageRequest page, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(Receivable.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("company_id").eq(companyId)))
        .setFirstResult((int) page.getOffset()).
        setMaxResults(page.getPageSize())
        .getResultList();
  }

  public Long countCompanyReceivablesPageAtSpecificRevision(Long companyId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(Receivable.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("company_id").eq(companyId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }
}
