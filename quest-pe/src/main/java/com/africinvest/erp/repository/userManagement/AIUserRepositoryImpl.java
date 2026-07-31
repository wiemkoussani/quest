package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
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

@SuppressWarnings("unused")
public class AIUserRepositoryImpl implements AIUserRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private AIUserRepository aiUserRepository;

  @Autowired
  private RoleRepository roleRepository;

  @Override
  public ResultListWrapper<AIUser> findAuthorizedUsersByRoleCriteria(List<Long> offices,
      List<Long> funds,
      List<Long> staticRolesIds, List<Long> deals, List<Long> positions) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<AIUser> query = criteriaBuilder.createQuery(AIUser.class);
    query.distinct(true);
    Root<AIUser> root = query.from(AIUser.class);
    List<Predicate> criteria = new ArrayList<>();

    if (!offices.isEmpty()) {
      Join<AIUser, Office> officeInCharge = root.join("office");
      criteria.add(officeInCharge.get("id").in(offices));
    }
    if (!staticRolesIds.isEmpty()) {
      Join<AIUser, Role> role = root.join("roles");
      criteria.add(role.get("id").in(staticRolesIds));
    }
    if (!positions.isEmpty()) {
      Join<AIUser, Parameter> position = root.join("position");
      criteria.add(position.get("id").in(positions));
    }
    if (!funds.isEmpty()) {
      Subquery<Fund> subqueryFund = query.subquery(Fund.class);
      Root<Fund> fundRoot = subqueryFund.from(Fund.class);

      Predicate fundInListPredicate = fundRoot.get("id").in(funds);
      Join<Fund, DynamicFundTeam> fundTeam = fundRoot.join("dynamicTeam");
      Join<DynamicFundTeam, TeamMemberInstance> memberInstances = fundTeam.join("teamMembers",
          JoinType.LEFT);
      Join<AIUser, TeamMemberInstance> concreteUser = memberInstances.join("concreteUser",
          JoinType.LEFT);
      subqueryFund.select(concreteUser.get("id"));
      subqueryFund.where(fundInListPredicate);
      criteria.add(criteriaBuilder.in(root.get("id")).value(subqueryFund));
    }
    if (!deals.isEmpty()) {
      Subquery<Deal> subqueryDeal = query.subquery(Deal.class);
      Root<Deal> dealRoot = subqueryDeal.from(Deal.class);

      Predicate dealInListPredicate = dealRoot.get("id").in(deals);
      Join<Deal, DynamicDealTeam> dealTeam = dealRoot.join("dynamicDealTeam");
      Join<DynamicDealTeam, TeamMemberInstance> memberInstances = dealTeam.join("teamMembers",
          JoinType.LEFT);
      Join<AIUser, TeamMemberInstance> concreteUser = memberInstances.join("concreteUser",
          JoinType.LEFT);
      subqueryDeal.select(concreteUser.get("id"));
      subqueryDeal.where(dealInListPredicate);
      criteria.add(criteriaBuilder.in(root.get("id")).value(subqueryDeal));
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<AIUser> typedQuery = entityManager.createQuery(query);
    Long count = (long) typedQuery.getResultList().size();
    return new ResultListWrapper<>(count, typedQuery.getResultList());
  }

  @Override
  public Page getRemovedUsers(int page, int itemPerPage) {
    List<Revision<Integer, AIUser>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);

    final AuditQuery countQuery = auditReader.createQuery()
        .forRevisionsOfEntity(AIUser.class, false, true)
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .addProjection(AuditEntity.id().count());

    long totalCount = (long) countQuery.getSingleResult();

    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(AIUser.class, false, true)
        .addOrder(AuditEntity.revisionNumber().desc())
        .add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setFirstResult(itemPerPage * (page - 1))
        .setMaxResults(itemPerPage);

    List queryResultList = query.getResultList();

    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      AIUser user = (AIUser) obj[0];
      revisions.add(aiUserRepository.findRevision(user.getId(), ri.getId()).get());

    }

    return new PageImpl<>(revisions, PageRequest.of(page - 1, itemPerPage), totalCount);

  }

  @Override
  public Page getRemovedRoles(int page, int itemPerPage) {
    List<Revision<Integer, Role>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Role.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Role role = (Role) obj[0];
      revisions.add(roleRepository.findRevision(role.getId(), ri.getId()).get());
    }

    final AuditQuery query1 = auditReader.createQuery()
        .forRevisionsOfEntity(Role.class, false, true);
    query1.add(AuditEntity.revisionType().eq(RevisionType.MOD));
    List queryResultList1 = query1.getResultList();
    for (Object object : queryResultList1) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Role role = (Role) obj[0];
      if (role.isDisabled()) {
        revisions.add(roleRepository.findRevision(role.getId(), ri.getId()).get());
      }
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
