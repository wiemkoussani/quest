package com.africinvest.erp.repository.relations;

import com.africinvest.erp.domain.relations.BidirectionalRelation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;

@SuppressWarnings("unused")
public class BidirectionalRelationRepositoryImpl implements BidirectionalRelationRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public BidirectionalRelation findAtSpecificRevision(Long relationId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (BidirectionalRelation) auditReader
        .createQuery()
        .forRevisionsOfEntity(
            BidirectionalRelation.class,
            true,
            false
        )
        .add(AuditEntity.id().eq(relationId))
        .add(AuditEntity.revisionNumber().le(revisionId))
        .addOrder(AuditEntity.revisionNumber().desc())
        .setMaxResults(1)
        .getSingleResult();
  }

}
