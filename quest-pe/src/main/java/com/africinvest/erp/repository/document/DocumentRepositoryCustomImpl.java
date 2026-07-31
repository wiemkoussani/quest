package com.africinvest.erp.repository.document;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.document.Document;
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
public class DocumentRepositoryCustomImpl implements DocumentRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private DocumentRepository documentRepository;

  @Override
  public Page getRemovedDocuments(int page, int itemPerPage) {
    List<Revision<Integer, Document>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);

    final AuditQuery countQuery = auditReader.createQuery()
        .forRevisionsOfEntity(Document.class, false, true)
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .addProjection(AuditEntity.id().count());

    long totalCount = (long) countQuery.getSingleResult();

    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Document.class, false, true)
        .addOrder(AuditEntity.revisionNumber().desc())
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setFirstResult(itemPerPage * (page - 1))
        .setMaxResults(itemPerPage);

    List queryResultList = query.getResultList();

    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Document document = (Document) obj[0];
      revisions.add(documentRepository.findRevision(document.getId(), ri.getId()).get());

    }
    return new PageImpl<>(revisions, PageRequest.of(page - 1, itemPerPage), totalCount);

  }
}
