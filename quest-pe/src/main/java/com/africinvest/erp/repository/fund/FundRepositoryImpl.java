package com.africinvest.erp.repository.fund;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQueryWithBlackList;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.financial.CashflowsStatement;
import com.africinvest.erp.domain.financial.ChangesInNetAssetsStatement;
import com.africinvest.erp.domain.financial.ComprehensiveIncomeStatement;
import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.fund.FundMeeting;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.hibernate.envers.query.AuditQuery;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;

@SuppressWarnings("unused")
@RequiredArgsConstructor
public class FundRepositoryImpl implements FundRepositoryCustom {

  @Lazy
  private final FundRepository fundRepository;
  private final FundContactsRepository fundContactsRepository;
  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public ResultListWrapper<Fund> findGlobalSearchFundByName(String word, AIUser currentUser) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Fund> query = criteriaBuilder.createQuery(Fund.class);
    query.distinct(true);
    Root<Fund> root = query.from(Fund.class);
    List<Predicate> criteria = new ArrayList<Predicate>();
    if (word != null) {
      Predicate namePredicate = criteriaBuilder.like(root.get("name"), "%" + word + "%");
      Predicate shortNamePredicate = criteriaBuilder.like(root.get("shortName"), "%" + word + "%");
      criteria.add(criteriaBuilder.or(namePredicate, shortNamePredicate));
    }
    if (currentUser != null) {
      Join<AIUser, Fund> fundOwner = root.join("fundOwners", JoinType.LEFT);
      Predicate ownerPredicate = criteriaBuilder.equal(fundOwner.get("id"), currentUser.getId());

      Subquery<RoleBasedAccessConfiguration> subqueryConfig = query.subquery(
          RoleBasedAccessConfiguration.class);
      Root<RoleBasedAccessConfiguration> configurationRoot = subqueryConfig
          .from(RoleBasedAccessConfiguration.class);
      subqueryConfig.select(configurationRoot.get("id"));

      Predicate configIsViewPredicate = criteriaBuilder
          .equal(configurationRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW);
      Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicConfig = configurationRoot
          .join("relatedConfiguration", JoinType.LEFT);
      Join<Fund, DynamicRoleBasedAccessConfiguration> configFund = dynamicConfig.join("relatedTo");
      Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, criteriaBuilder,
          configurationRoot,
          currentUser);
      subqueryConfig.where(
          criteriaBuilder.and(configIsViewPredicate, criteriaBuilder.exists(userSubQuery),
              criteriaBuilder.equal(configFund.get("id"), root.get("id"))));
      Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = query
          .subquery(RoleBasedAccessConfiguration.class);
      Root<RoleBasedAccessConfiguration> emptyConfigurationRoot = emptySubqueryConfig
          .from(RoleBasedAccessConfiguration.class);
      emptySubqueryConfig.select(emptyConfigurationRoot.get("id"));

      Predicate emptyConfigIsViewPredicate = criteriaBuilder
          .equal(emptyConfigurationRoot.<OperationTypeEnum>get("operation"),
              OperationTypeEnum.VIEW);
      Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> emptyDynamicConfig = emptyConfigurationRoot
          .join("relatedConfiguration", JoinType.LEFT);
      Join<Fund, DynamicRoleBasedAccessConfiguration> emptyConfigFund = emptyDynamicConfig.join(
          "relatedTo");
      Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQueryWithBlackList(query,
          criteriaBuilder,
          emptyConfigurationRoot, currentUser);
      emptySubqueryConfig.where(criteriaBuilder.and(criteriaBuilder.exists(emptyUserSubQuery),
          emptyConfigIsViewPredicate, criteriaBuilder.equal(emptyConfigFund.get("id"), root.get("id"))));
      Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
      Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
      superAdminSubQuery.select(superAdmin.get("id"));
      Predicate idPredicate = criteriaBuilder.equal(superAdmin.get("id"), currentUser.getId());
      Predicate superAdminPredicate = criteriaBuilder.equal(superAdmin.get("superAdmin"),
          criteriaBuilder.literal(true));
      superAdminSubQuery.where(criteriaBuilder.and(idPredicate, superAdminPredicate));
      criteria.add(criteriaBuilder.or(criteriaBuilder.exists(superAdminSubQuery), ownerPredicate,
          criteriaBuilder.exists(emptySubqueryConfig), criteriaBuilder.exists(subqueryConfig)));
    }
    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<Fund> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<Fund>(count, typedQuery.getResultList());
  }

  @Override
  public Page getRemovedFunds(int page, int itemPerPage) {
    List<Revision<Integer, Fund>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Fund.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Fund fund = (Fund) obj[0];
      revisions.add(fundRepository.findRevision(fund.getId(), ri.getId()).get());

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
  public List<FundContacts> findDeletedFundContacts(Long fundId, Integer revisionNumber) {
    List<FundContacts> fundContacts = new ArrayList<FundContacts>();

    Revision revision = fundRepository.findRevisions(fundId).stream().filter(rev ->
            (rev.getMetadata().getRevisionType().name().equals("UPDATE")))
        .reduce((first, second) -> second).get();

    Fund fund = (Fund) revision.getEntity();
    for (FundContacts fundContact : fund.getFundContacts()) {
      Revision<Integer, FundContacts> lastRemovedContacts = fundContactsRepository.findRevision(
          fundContact.getId(), revisionNumber).get();
      fundContacts.add(lastRemovedContacts.getEntity());
    }

    return fundContacts;
  }

  public List getFundFinancialPositionStatementPageAtSpecificRevision(Long fundId,
      PageRequest pageRequest,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FinancialPositionStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public List<ComprehensiveIncomeStatement> getFundComprehensiveIncomeStatementPageAtSpecificRevision(
      Long fundId, PageRequest pageRequest,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(ComprehensiveIncomeStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public List getFundChangesInNetAssetsStatementPageAtSpecificRevision(
      Long fundId, PageRequest pageRequest,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(ChangesInNetAssetsStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public List getFundCashflowsStatementPageAtSpecificRevision(Long fundId,
      PageRequest pageRequest,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(CashflowsStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public Long countComprehensiveIncomeStatemenAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(ComprehensiveIncomeStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public Long countFundFinancialPositionStatementAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(FinancialPositionStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public Long countChangesInNetAssetsStatementAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(ChangesInNetAssetsStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public Long countCashflowsStatementAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(CashflowsStatement.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public List findFundMeetingsAtSpecificRevision(Long fundId,
      Integer revisionId, PageRequest pageRequest) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(FundMeeting.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public Long countFundMeetingsAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(FundMeeting.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public List findFundDocumentsAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(Document.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("africinvestEntity_id").eq(fundId))
        .getResultList();
  }

  public List findFundNoticesPageAtSpecificRevision(Long fundId,
      Integer revisionId, PageRequest pageRequest) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(Notice.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .setFirstResult((int) pageRequest.getOffset()).
        setMaxResults(pageRequest.getPageSize())
        .getResultList();
  }

  public Long countFundNoticesAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery()
        .forRevisionsOfEntity(Notice.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(fundId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public Long countFundFundContactsAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery().forRevisionsOfEntity(FundContacts.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("fund_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public List findFundFundContactsAtSpecificRevision(Long fundId,
      Integer revisionId, int page, int itemPerPage) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundContacts.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("fund_id").eq(fundId))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public List findFundDocumentAccessConfigAtSpecificRevision(Long fundId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundDocumentAccessConfig.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("fund_id").eq(fundId))
        .getResultList();
  }

  public Fund findFundAtSpecificRevision(Long fundId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Fund) auditReader.createQuery().forRevisionsOfEntity(Fund.class, true, false)
        .add(AuditEntity.id().eq(fundId))
        .add(AuditEntity.revisionNumber().le(revisionId))
        .addOrder(AuditEntity.revisionNumber().desc())
        .setMaxResults(1)
        .getSingleResult();
  }

}
