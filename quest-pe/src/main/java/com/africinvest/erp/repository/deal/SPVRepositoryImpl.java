package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.deal.FinancialSPV;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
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
import org.springframework.stereotype.Component;

@Component
public class SPVRepositoryImpl implements SPVRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;
  @Autowired
  private SPVRepository spvRepository;
  @Autowired
  private FinancialSPVRepository financialSPVRepository;

  @Override
  public Page getRemovedSPV(int page, int itemPerPage) {
    List<Revision<Integer, SPV>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery().forRevisionsOfEntity(SPV.class, false, true)
        .addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      SPV spv = (SPV) obj[0];
      revisions.add(spvRepository.findRevision(spv.getId(), ri.getId()).get());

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
  public List<FinancialSPV> getRemovedFinancials(Long id, Integer revisionNumber) {
    List<FinancialSPV> financialSPVS = new ArrayList<FinancialSPV>();
    Revision revision = spvRepository.findRevisions(id).stream().filter(rev ->
            (rev.getMetadata().getRevisionType().name().equals("UPDATE")))
        .reduce((first, second) -> second).get();

    SPV spv = (SPV) revision.getEntity();
    for (FinancialSPV financialSPV : spv.getFinancialsSpv()) {
      Revision<Integer, FinancialSPV> lastRemovedFinancial = financialSPVRepository.findRevision(
          financialSPV.getId(), revisionNumber).get();
      financialSPVS.add(lastRemovedFinancial.getEntity());
    }

    return financialSPVS;
  }

  public List findAllEventsBySPVAtSpecificRevision(Long spvId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(ShareholdingEvent.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("spv_id").eq(spvId)))
        .getResultList();
  }
}
