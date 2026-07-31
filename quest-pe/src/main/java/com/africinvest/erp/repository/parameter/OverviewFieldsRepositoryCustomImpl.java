package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.OverviewFields;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;

@SuppressWarnings("unused")
public class OverviewFieldsRepositoryCustomImpl implements OverviewFieldsRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  public List<OverviewFields> findAllAtSpecificRevision(Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    AuditQuery q = auditReader.createQuery().forRevisionsOfEntity(OverviewFields.class, true, false);
    q.add(
        AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext());
    return q.getResultList();
  }
}
