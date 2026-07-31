package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.ProcessInstance;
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
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.history.Revision;

public class DealAuditRepositoryImpl implements DealAuditRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  @Lazy
  private DealRepository dealRepository;


  @SuppressWarnings("Duplicates")
  @Override
  public Page getRemovedDeals(int page, int itemPerPage) {
    List<Revision<Integer, Deal>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Deal.class, false, true)
        .addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Deal deal = (Deal) obj[0];
      revisions.add(dealRepository.findRevision(deal.getId(), ri.getId()).get());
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
  public Revision getLastUpdatedDeal(Long id) {
    Revision lastUpdateDeal = dealRepository.findRevisions(id).stream().filter(rev ->
        rev.getMetadata().getRevisionType().name().equals("UPDATE")
    ).reduce((first, second) -> second).get();
    return lastUpdateDeal;
  }

  public Deal findDealAtSpecificRevision(Long dealId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List singleResult = auditReader.createQuery()
        .forRevisionsOfEntity(Deal.class, true, false)
        .add(AuditEntity.id().eq(dealId))
        .add(AuditEntity.revisionNumber().le(revisionId))
        .addOrder(AuditEntity.revisionNumber().desc()).getResultList();
    if (singleResult.isEmpty()) {
      return null;
    } else {
      return (Deal) singleResult.get(0);
    }
  }

  public List findDealStakeholdersAtSpecificRevision(Long dealId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List result = auditReader
        .createQuery()
        .forRevisionsOfEntity(Stakeholder.class, true, false)
        .add(AuditEntity.and(
            AuditEntity
                .revisionNumber()
                .maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity
                .property("deal_id")
                .eq(dealId))
        )
        .getResultList();
    System.out.println(result);
    return result;
  }

  public ExitOutlook findDealExitOutlookAtSpecificRevision(Long dealId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    Integer revisionN = (Integer) auditReader.createQuery()
        .forRevisionsOfEntity(ExitOutlook.class, true, true)
        .add(AuditEntity.and(AuditEntity.revisionNumber().between(0, revisionId),
            AuditEntity.property("deal_id").eq(dealId)))
        .addProjection(AuditEntity.revisionNumber().max())
        .getSingleResult();
    return (ExitOutlook) auditReader.createQuery()
        .forRevisionsOfEntity(ExitOutlook.class, true, false)
        .add(AuditEntity.revisionNumber().eq(revisionN)).getSingleResult();
  }

  public List findDealProcessInstancesAtSpecificRevision(List<Long> ids, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List result = auditReader.createQuery().forRevisionsOfEntity(ProcessInstance.class, true, false)
        .add(AuditEntity.property("id").in(ids))
        .add(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext())
        .getResultList();
    System.out.println(result);
    return result;
  }

  @Override
  public DynamicStatusModificationRequest findDynamicStatusModificationRequestAtSpecificRevision(
      Long dealId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List result = auditReader.createQuery()
        .forRevisionsOfEntity(DynamicStatusModificationRequest.class, true, false)
        .add(AuditEntity.property("deal_id").eq(dealId))
        .add(AuditEntity.property("validated").isNull())
        .add(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext())
        .addOrder(AuditEntity.revisionNumber().desc())
        .getResultList();
    if (!result.isEmpty()) {
      return (DynamicStatusModificationRequest) result.get(0);
    } else {
      return null;
    }
  }


}
