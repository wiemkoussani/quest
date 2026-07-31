package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.fund.ValuationHistory;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
public class ValuationHistoryRepositoryImpl implements ValuationHistoryRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;
  @Autowired
  private ValuationHistoryRepository valuationHistoryRepository;

  @Override
  public Page getRemovedValuations(int page, int itemPerPage) {
    List<Revision<Integer, ValuationHistory>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);

    final AuditQuery countQuery = auditReader.createQuery()
        .forRevisionsOfEntity(ValuationHistory.class, false, true)
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .addProjection(AuditEntity.id().count());

    long totalCount = (long) countQuery.getSingleResult();

    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(ValuationHistory.class, false, true)
        .addOrder(AuditEntity.revisionNumber().desc())
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setFirstResult(itemPerPage * (page - 1))
        .setMaxResults(itemPerPage);

    List queryResultList = query.getResultList();

    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      ValuationHistory valuationHistory = (ValuationHistory) obj[0];
      revisions.add(
          valuationHistoryRepository.findRevision(valuationHistory.getId(), ri.getId()).get());
    }

    return new PageImpl<>(revisions, PageRequest.of(page - 1, itemPerPage), totalCount);

  }

  public List getValuationHistoryPageAtSpecificRevision(Long fundId,
      Integer revisionId, int page, int itemPerPage) {
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(ValuationHistory.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public List getValuationHistoryAtSpecificRevision(Long fundId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(ValuationHistory.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .getResultList();
  }

  public Long countValuationHistoryAtSpecificRevision(Long fundId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(ValuationHistory.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  @Override
  public List getValuationHistory(Long fundId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(ValuationHistory.class, true, false)
        .add(AuditEntity.property("fund_id").eq(fundId))
        .getResultList();
  }
}
