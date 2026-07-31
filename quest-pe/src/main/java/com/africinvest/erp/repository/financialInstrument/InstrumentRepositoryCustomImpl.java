package com.africinvest.erp.repository.financialInstrument;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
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
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Service;

@Service
public class InstrumentRepositoryCustomImpl implements InstrumentRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private InstrumentInfoRepository instrumentInfoRepository;

  @Override
  public Page getRemovedInstruments(int page, int itemPerPage) {
    List<Revision<Integer, InstrumentInfo>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);

    final AuditQuery countQuery = auditReader.createQuery()
        .forRevisionsOfEntity(InstrumentInfo.class, false, true)
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .addProjection(AuditEntity.id().count());

    long totalCount = (long) countQuery.getSingleResult();

    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(InstrumentInfo.class, false, true)
        .addOrder(AuditEntity.revisionNumber().desc())
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setFirstResult(itemPerPage * (page - 1))
        .setMaxResults(itemPerPage);

    List queryResultList = query.getResultList();

    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      InstrumentInfo instrumentInfo = (InstrumentInfo) obj[0];
      revisions.add(instrumentInfoRepository.findRevision(instrumentInfo.getId(), ri.getId()).get());

    }

    return new PageImpl<>(revisions, PageRequest.of(page - 1, itemPerPage), totalCount);
  }
}
