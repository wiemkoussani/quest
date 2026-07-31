package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeMembership;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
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
public class CommitteeMeetingRepositoryImpl implements CommitteeMeetingRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;
  @Autowired
  private CommitteeMeetingRepository committeeMeetingRepository;

  @Override
  public ResultListWrapper<CommitteeMeeting> findCommitteeCustom(Long dealId, List<Long> types,
      Date date, List<Long> locations, List<Long> userIds, Pageable pageable, boolean isPageable) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<CommitteeMeeting> query = criteriaBuilder.createQuery(CommitteeMeeting.class);
    query.distinct(true);
    Root<CommitteeMeeting> root = query.from(CommitteeMeeting.class);
    List<Predicate> criteria = new ArrayList<Predicate>();
    if (dealId != null) {
      Join<CommitteeMeeting, Deal> deal = root.join("deal");
      criteria.add(criteriaBuilder.equal(deal.<Long>get("id"), dealId));
    }
    if (!types.isEmpty()) {
      criteria.add(root.get("committeeMemberType").in(types));
    }
    if (!locations.isEmpty()) {
      criteria.add(root.get("committeeLocation").in(locations));
    }
    if (!userIds.isEmpty()) {
      Join<CommitteeMeeting, AIUser> user = root.join("participants");
      criteria.add(user.get("id").in(userIds));
    }
    if (date != null) {
      criteria.add(criteriaBuilder.equal(root.<Date>get("date"), date));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<CommitteeMeeting> typedQuery = entityManager.createQuery(query);
    Long count = (long) typedQuery.getResultList().size();
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<CommitteeMeeting>(count, typedQuery.getResultList());
  }

  public List findCompanyCommitteAtSpecificRevision(
      Long companyId, Integer revisionId, PageRequest pageRequest) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(CommitteeMeeting.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("company_id").eq(companyId)))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public Page<Object[]> findMemberShipByMemberTypeIdAtSpecificRevision(Long memberTypeId, int page,
      int itemPerPage) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List<Object[]> resultList = auditReader.createQuery()
        .forRevisionsOfEntity(CommitteeMembership.class, false, false)
        .add(AuditEntity.property("committeeMemberType_id").eq(memberTypeId))
        .setFirstResult(page)
        .setMaxResults(itemPerPage)
        .addOrder(AuditEntity.revisionNumber().desc())

        .getResultList();
    Long count = (Long) auditReader.createQuery()
        .forRevisionsOfEntity(CommitteeMembership.class, false, false)
        .add(AuditEntity.property("committeeMemberType_id").eq(memberTypeId))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
    return new PageImpl(resultList, PageRequest.of(page, itemPerPage), count);
  }

  public Page<CommitteeFollowUp> findCommitteFollowUpByCommitteeIdAtSpecificRevision(Long id,
      Integer revisionId, PageRequest page) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    List<CommitteeFollowUp> resultList = auditReader.createQuery()
        .forRevisionsOfEntity(CommitteeFollowUp.class, true, false)
        .add(AuditEntity.property("committee_id").eq(id))
        .add(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext())
        .setFirstResult(page.getPageNumber())
        .setMaxResults(page.getPageSize())
        .getResultList();
    Long count = (Long) auditReader.createQuery()
        .forRevisionsOfEntity(CommitteeFollowUp.class, true, false)
        .add(AuditEntity.property("committee_id").eq(id))
        .add(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext())
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
    return new PageImpl(resultList, page, count);
  }

  @Override
  public Page getRemovedCommittees(int page, int itemPerPage) {
    List<Revision<Integer, CommitteeMeeting>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(CommitteeMeeting.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      CommitteeMeeting committeeMeeting = (CommitteeMeeting) obj[0];
      revisions.add(committeeMeetingRepository.findRevision(committeeMeeting.getId(), ri.getId()).get());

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
}
