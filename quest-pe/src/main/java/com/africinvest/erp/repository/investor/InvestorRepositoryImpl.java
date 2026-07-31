package com.africinvest.erp.repository.investor;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQueryWithBlackList;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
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
import org.hibernate.Session;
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
public class InvestorRepositoryImpl implements InvestorRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private InvestorRepository investorRepository;

  @Autowired
  private KYCInvestorRepository kycInvestorRepository;

  @Autowired
  private InvestorVehicleRepository investorVehicleRepository;

  @Override
  public ResultListWrapper<Investor> findInvestorCustomFilter(List<String> institutionNames,
      List<String> categories,
      List<String> adress, List<String> about, List<Long> countries, Pageable pageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Investor> query = criteriaBuilder.createQuery(Investor.class);
    query.distinct(true);
    Root<Investor> root = query.from(Investor.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!categories.isEmpty()) {
      Join<Investor, Parameter> type = root.join("category");
      criteria.add(type.get("value").in(categories));
    }

    if (!institutionNames.isEmpty()) {
      criteria.add(root.get("institutionName").in(institutionNames));
    }
    if (!about.isEmpty()) {
      criteria.add(root.get("about").in(about));
    }
    if (!adress.isEmpty()) {
      criteria.add(root.get("adress").in(adress));
    }
    if (!countries.isEmpty()) {
      for (Long country : countries) {
        List<Long> locations = new ArrayList<Long>();
        locations.add(country);
        Join<Investor, Location> location = root.join("countries");
        criteria.add(location.get("id").in(locations));
      }
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Investor> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    typedQuery.setMaxResults(pageable.getPageSize());
    typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    return new ResultListWrapper<Investor>(count, typedQuery.getResultList());
  }

  @Override
  public ResultListWrapper<Investor> findGlobalSearchInvestorByName(String word,
      AIUser currentUser) {
    Session session = entityManager.unwrap(Session.class);
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Investor> query = criteriaBuilder.createQuery(Investor.class);
    query.distinct(true);
    Root<Investor> root = query.from(Investor.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (word != null) {
      Predicate shortNamePredicate = criteriaBuilder.like(root.get("shortName"), "%" + word + "%");
      criteria.add(shortNamePredicate);
    }

    if (currentUser != null) {
      Join<AIUser, Investor> investorOwner = root.join("investorOwners", JoinType.LEFT);
      Predicate ownerPredicate = criteriaBuilder.equal(investorOwner.get("id"), currentUser.getId());

      Subquery<RoleBasedAccessConfiguration> subqueryConfig = query.subquery(
          RoleBasedAccessConfiguration.class);
      Root<RoleBasedAccessConfiguration> configurationRoot = subqueryConfig
          .from(RoleBasedAccessConfiguration.class);
      subqueryConfig.select(configurationRoot.get("id"));

      Predicate configIsViewPredicate = criteriaBuilder
          .equal(configurationRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW);
      Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicConfig = configurationRoot
          .join("relatedConfiguration", JoinType.LEFT);
      Join<Investor, DynamicRoleBasedAccessConfiguration> investorConfig = dynamicConfig.join(
          "relatedTo");
      Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, criteriaBuilder,
          configurationRoot,
          currentUser);
      subqueryConfig.where(
          criteriaBuilder.and(configIsViewPredicate, criteriaBuilder.exists(userSubQuery),
              criteriaBuilder.equal(investorConfig.get("id"), root.get("id"))));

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
      Join<Investor, DynamicRoleBasedAccessConfiguration> emptyConfigInvestor = emptyDynamicConfig
          .join("relatedTo");
      Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQueryWithBlackList(query,
          criteriaBuilder,
          emptyConfigurationRoot, currentUser);
      emptySubqueryConfig.where(criteriaBuilder.and(criteriaBuilder.exists(emptyUserSubQuery),
          emptyConfigIsViewPredicate, criteriaBuilder.equal(emptyConfigInvestor.get("id"), root.get("id"))));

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
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Investor> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<Investor>(count, typedQuery.getResultList());
  }

  @Override
  public Page getRemovedInvestors(int page, int itemPerPage) {
    List<Revision<Integer, Investor>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Investor.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Investor investor = (Investor) obj[0];
      revisions.add(investorRepository.findRevision(investor.getId(), ri.getId()).get());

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
  public KYCInvestor getRemovedKYCInvestor(Long investorId, Integer revisionNumber) {
    Revision revision = investorRepository.findRevisions(investorId).stream().filter(rev ->
            (rev.getMetadata().getRevisionType().name().equals("UPDATE")))
        .reduce((first, second) -> second).get();

    Investor investor = (Investor) revision.getEntity();

    Revision<Integer, KYCInvestor> lastRemovedKyc = kycInvestorRepository.findRevision(
        investor.getKycInvestor().getId(), revisionNumber).get();

    KYCInvestor kyc = (KYCInvestor) lastRemovedKyc.getEntity();
    return kyc;
  }

  @Override
  public List<InvestorVehicle> getRemovedVehicles(Long investorId) {
    List<InvestorVehicle> investorVehicles = new ArrayList<InvestorVehicle>();

    Revision revision = investorRepository.findRevisions(investorId).stream().filter(rev ->
            (rev.getMetadata().getRevisionType().name().equals("UPDATE")))
        .reduce((first, second) -> second).get();

    Investor investor = (Investor) revision.getEntity();
    for (InvestorVehicle investorVehicle : investorVehicleRepository.findVehiclesByInvestor(investor.getId())) {
      Revision<Integer, InvestorVehicle> lastRemovedVehicle = investorVehicleRepository.findRevisions(
          investorVehicle.getId()).stream().filter(rev ->
          rev.getMetadata().getRevisionType().name().equals("DELETE")
      ).reduce((first, second) -> second).get();
      investorVehicles.add(lastRemovedVehicle.getEntity());
    }

    return investorVehicles;
  }


  public Investor findInvestorAtSpecificRevision(Long investorId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Investor) auditReader.createQuery().forRevisionsOfEntity(Investor.class, true, false)
        .add(AuditEntity.id().eq(investorId))
        .add(AuditEntity.revisionNumber().le(revisionId))
        .addOrder(AuditEntity.revisionNumber().desc())
        .setMaxResults(1)
        .getSingleResult();
  }

  public List findInvestorVehiclesAtSpecificRevision(Long investorId,
      Integer revisionId, int page, int itemPerPage) {
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(InvestorVehicle.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("parentInvestor_id").eq(investorId))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public Long countInvestorVehiclesAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery().forRevisionsOfEntity(InvestorVehicle.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("parentInvestor_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public List findInvestorBankAccountsAtSpecificRevision(List<Long> investorsIds,
      Integer revisionId, int page, int itemPerPage) {
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(BankAccount.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("investor_id").in(investorsIds))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public Long countInvestorBankAccountsAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery().forRevisionsOfEntity(BankAccount.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("investor_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }

  public Long countInvestorFundContactsAtSpecificRevision(
      Long parentEntityId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Long) auditReader.createQuery().forRevisionsOfEntity(FundContacts.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("investor_id").eq(parentEntityId)))
        .addProjection(AuditEntity.revisionNumber().count()).getSingleResult();
  }


  public List findInvestorFundContactsAtSpecificRevision(Long investorId,
      Integer revisionId, int page, int itemPerPage) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundContacts.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("investor_id").eq(investorId))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }

  public List findInvestorVehicleFundContactsAtSpecificRevision(Long investorVehicleId,
      Integer revisionId, int page, int itemPerPage) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    Pageable pageable = PageRequest.of(page - 1, itemPerPage);
    return auditReader.createQuery()
        .forRevisionsOfEntity(FundContacts.class, true, false)
        .add(AuditEntity.revisionNumber().maximize()
            .add(AuditEntity.revisionNumber().le(revisionId))
            .computeAggregationInInstanceContext()
        )
        .add(AuditEntity.property("vehicle_id").eq(investorVehicleId))
        .setFirstResult((int) pageable.getOffset()).
        setMaxResults(pageable.getPageSize())
        .getResultList();
  }
}
