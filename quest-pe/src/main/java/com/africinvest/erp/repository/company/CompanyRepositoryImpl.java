package com.africinvest.erp.repository.company;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQueryWithBlackList;

import com.africinvest.erp.domain.audit.CustomRevisionEntity;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.GICSParticipation;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.CapTable;
import com.africinvest.erp.domain.company.CoInvestor;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.CompanyFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyGridDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.fund.ActionRepository;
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
public class CompanyRepositoryImpl implements CompanyRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private CompanyRepository companyRepository;

  @Autowired
  private ActionRepository actionRepository;

  @Autowired
  private CoInvestorRepository coInvestorRepository;

  @SuppressWarnings("Duplicates")
  @Override
  public ResultListWrapper<CompanyGridDto> findFilteredPage(CompanyFilterDto filter,
      Pageable pageRequest) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery<CompanyGridDto> criteriaQuery = criteriaBuilder.createQuery(CompanyGridDto.class);
    criteriaQuery.distinct(true);
    Root<Company> root = criteriaQuery.from(Company.class);
    criteriaQuery.select(criteriaBuilder.construct(
        CompanyGridDto.class,
        root.get("id"),
        root.get("shortName"),
        root.join("country").get("id"),
        root.join("country").get("name"),
        root.join("currency").get("id"),
        root.join("currency").get("name"),
        root.join("financialESGSector").get("id"),
        root.join("financialESGSector").get("value"),
        root.join("office").get("id"),
        root.join("office").get("officeName")
    ));
    List<Predicate> allPredicates = new ArrayList<>();
    if (!filter.getOfficesInCharge().isEmpty()) {
      Predicate officePredicate = createOfficePredicate(filter, root);
      allPredicates.add(officePredicate);
    }
    if (!filter.getFunds().isEmpty()) {
      Predicate fundPredicate = createFundPredicate(filter, root, criteriaBuilder);
      allPredicates.add(fundPredicate);
    }
    if (!filter.getInternalSectors().isEmpty()) {
      Predicate fundPredicate = createInternalSectorPredicate(filter, root);
      allPredicates.add(fundPredicate);
    }
    if (!filter.getSectors().isEmpty()) {
      Predicate fundPredicate = createSectorPredicate(filter, root);
      allPredicates.add(fundPredicate);
    }
    if (!filter.getRegions().isEmpty()) {
      Predicate fundPredicate = createRegionPredicate(filter, root);
      allPredicates.add(fundPredicate);
    }

    Predicate conjunction = criteriaBuilder.and(allPredicates.toArray(new Predicate[0]));
    criteriaQuery.where(conjunction);
    TypedQuery<CompanyGridDto> typedQuery = entityManager.createQuery(criteriaQuery);
    typedQuery.setMaxResults(pageRequest.getPageSize());
    typedQuery.setFirstResult(pageRequest.getPageNumber() * pageRequest.getPageSize());
    List<CompanyGridDto> queryResult = typedQuery.getResultList();

    TypedQuery<CompanyGridDto> cQuery = entityManager.createQuery(criteriaQuery);
    Long count = (long) cQuery.getResultList().size(); // <-- Workaround
//		Long companyCount = getCompanyCount(criteriaBuilder, conjunction);
    return new ResultListWrapper<>(count, queryResult);
  }

  private Predicate createInternalSectorPredicate(CompanyFilterDto filter, Root<Company> root) {
    Join<Company, Parameter> parameterJoin = root.join("africinvestSector");
    return parameterJoin.get("id").in(filter.getInternalSectors());
  }

  private Predicate createRegionPredicate(CompanyFilterDto filter, Root<Company> root) {
    Join<Company, Location> locationJoin = root.join("country");
    return locationJoin.get("id").in(filter.getRegions());
  }

  @SuppressWarnings("Duplicates")
  private Predicate createSectorPredicate(CompanyFilterDto filter, Root<Company> root) {
    Join<Company, GICSParticipation> gicsParticipationJoin = root.join("sectorsParticipation");
    Join<GICSParticipation, GICS> sectorJoin = gicsParticipationJoin.join("sector");
    return sectorJoin.get("id").in(filter.getSectors());
  }

  @SuppressWarnings("Duplicates")
  private Predicate createFundPredicate(CompanyFilterDto filter, Root<Company> root,
      CriteriaBuilder criteriaBuilder) {
    Join<Company, Deal> deal = root.join("deals");
    Join<Deal, InvestmentEntity> invest = deal.join("firstInvestment", JoinType.LEFT);
    Join<InvestmentEntity, Fund> fund = invest.join("investmentEntity", JoinType.LEFT);
    Join<Deal, InvestmentEntity> secondInvest = deal.join("coInvestments", JoinType.LEFT);
    Join<InvestmentEntity, Fund> fundSecondInvest = secondInvest.join("investmentEntity",
        JoinType.LEFT);
    return criteriaBuilder.or(fund.get("id").in(filter.getFunds()),
        fundSecondInvest.get("id").in(filter.getFunds()));
  }

  private Predicate createOfficePredicate(CompanyFilterDto filter, Root<Company> root) {
    Join<Company, Office> officeJoin = root.join("office");
    return officeJoin.get("id").in(filter.getOfficesInCharge());
  }

  @Override
  public ResultListWrapper<Company> findCompanyByProfile(List<Long> locations,
      List<Long> officesInCharge,
      List<Long> sectors,
      List<Long> primarySectors,
      List<Long> secondarySectors,
      List<Long> excludedCompanies,
      List<Long> funds) {

    Session session = entityManager.unwrap(Session.class);
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Company> query = criteriaBuilder.createQuery(Company.class);
    query.distinct(true);
    Root<Company> root = query.from(Company.class);
    List<Predicate> criteria = new ArrayList<>();

    if (!officesInCharge.isEmpty()) {
      Join<Company, Office> officeInCharge = root.join("office");
      criteria.add(officeInCharge.get("id").in(officesInCharge));
    }

    if (!locations.isEmpty()) {
      Join<Company, Address> address = root.join("fullAddress");
      Join<Address, Location> location = address.join("country");

      criteria.add(location.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Company, GICSParticipation> gicsParticipation = root.join("sectorsParticipation");
      Join<GICSParticipation, GICS> sector = gicsParticipation.join("sector");
      criteria.add(sector.get("id").in(sectors));
    }
    if (!primarySectors.isEmpty()) {
      Join<Company, GICS> primarySector = root.join("companySector");

      criteria.add(primarySector.get("id").in(primarySectors));
    }
    if (!secondarySectors.isEmpty()) {
      Join<Company, GICS> secondarySector = root.join("companyGroupIndustry");

      criteria.add(secondarySector.get("id").in(secondarySectors));
    }

    if (!excludedCompanies.isEmpty()) {
      Predicate notIn = root.get("id").in(excludedCompanies).not();
      criteria.add(notIn);
    }

    if (!funds.isEmpty()) {
      Join<Company, Deal> deal = root.join("deals");
      Join<Deal, InvestmentEntity> invest = deal.join("firstInvestment", JoinType.LEFT);
      Join<InvestmentEntity, Fund> fund = invest.join("investmentEntity", JoinType.LEFT);
      Join<Deal, InvestmentEntity> secondInvest = deal.join("coInvestments", JoinType.LEFT);
      Join<InvestmentEntity, Fund> fundSecondInvest = secondInvest.join("investmentEntity",
          JoinType.LEFT);

      criteria.add(
          criteriaBuilder.or(fund.get("id").in(funds), fundSecondInvest.get("id").in(funds)));

    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<Company> typedQuery = entityManager.createQuery(query);
    Long count = (long) typedQuery.getResultList().size();
    return new ResultListWrapper<>(count, typedQuery.getResultList());
  }

  @Override
  public ResultListWrapper<Company> findCompanyByComparatorFilter(List<Long> companies,
      List<Long> sectors,
      List<Long> funds, List<Long> locations) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery<Company> query = criteriaBuilder.createQuery(Company.class);
    query.distinct(true);
    Root<Company> root = query.from(Company.class);
    List<Predicate> criteria = new ArrayList<>();

    if (!companies.isEmpty()) {
      criteria.add(root.get("id").in(companies));
    }

    if (!locations.isEmpty()) {
      Join<Company, Location> location = root.join("country");
      criteria.add(location.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Company, GICSParticipation> gicsParticipation = root.join("sectorsParticipation");
      Join<GICSParticipation, GICS> sector = gicsParticipation.join("sector");
      criteria.add(sector.get("id").in(sectors));
    }

    if (!funds.isEmpty()) {
      Join<Company, Deal> deal = root.join("deals");
      Join<Deal, InvestmentEntity> invest = deal.join("firstInvestment");
      Join<InvestmentEntity, Fund> fund = invest.join("investmentEntity");
      criteria.add(fund.get("id").in(funds));
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<Company> typedQuery = entityManager.createQuery(query);
    Long count = (long) typedQuery.getResultList().size();
    return new ResultListWrapper<>(count, typedQuery.getResultList());

  }

  @Override
  public ResultListWrapper<Company> findGlobalSearchCompanyByName(String word, AIUser currentUser) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery<Company> query = criteriaBuilder.createQuery(Company.class);
    query.distinct(true);
    Root<Company> root = query.from(Company.class);
    List<Predicate> criteria = new ArrayList<>();

    Predicate categoryPredicate = criteriaBuilder.equal(root.get("category"),
        AfricinvestEntityCategoryEnum.OTHER);
    criteria.add(categoryPredicate);

    if (word != null) {
      Predicate namePredicate = criteriaBuilder.like(root.get("name"), "%" + word + "%");
      Predicate shortNamePredicate = criteriaBuilder.like(root.get("shortName"), "%" + word + "%");
      criteria.add(criteriaBuilder.or(namePredicate, shortNamePredicate));
    }

    if (currentUser != null) {
      Join<AIUser, Company> companyOwner = root.join("companyOwners", JoinType.LEFT);
      Predicate ownerPredicate = criteriaBuilder.equal(companyOwner.get("id"), currentUser.getId());

      Subquery<RoleBasedAccessConfiguration> subqueryConfig = query.subquery(
          RoleBasedAccessConfiguration.class);
      Root<RoleBasedAccessConfiguration> configurationRoot = subqueryConfig
          .from(RoleBasedAccessConfiguration.class);
      subqueryConfig.select(configurationRoot.get("id"));

      Predicate configIsViewPredicate = criteriaBuilder
          .equal(configurationRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW);
      Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicConfig = configurationRoot
          .join("relatedConfiguration", JoinType.LEFT);
      Join<Company, DynamicRoleBasedAccessConfiguration> configCompany = dynamicConfig.join(
          "relatedTo");
      Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, criteriaBuilder,
          configurationRoot,
          currentUser);
      subqueryConfig.where(
          criteriaBuilder.and(configIsViewPredicate, criteriaBuilder.exists(userSubQuery),
              criteriaBuilder.equal(configCompany.get("id"), root.get("id"))));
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
      Join<Company, DynamicRoleBasedAccessConfiguration> emptyConfigCompany = emptyDynamicConfig
          .join("relatedTo");
      Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQueryWithBlackList(query,
          criteriaBuilder,
          emptyConfigurationRoot, currentUser);
      emptySubqueryConfig.where(criteriaBuilder.and(criteriaBuilder.exists(emptyUserSubQuery),
          emptyConfigIsViewPredicate, criteriaBuilder.equal(emptyConfigCompany.get("id"), root.get("id"))));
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
    List<Predicate> predicates = new ArrayList<>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    TypedQuery<Company> typedQuery = entityManager.createQuery(query);
    Long count = (long) typedQuery.getResultList().size();
    return new ResultListWrapper<>(count, typedQuery.getResultList());
  }


  @Override
  public Page getRemovedCompanies(int page, int itemPerPage) {
    List<Revision<Integer, Company>> revisions = new ArrayList<>();
    final AuditReader auditReader = AuditReaderFactory.get(entityManager);
    final AuditQuery query = auditReader.createQuery()
        .forRevisionsOfEntity(Company.class, false, true).addOrder(AuditEntity.revisionNumber().desc());
    query.add(AuditEntity.revisionType().eq(RevisionType.DEL))
        .setMaxResults(itemPerPage * (page + 1));

    List queryResultList = query.getResultList();
    for (Object object : queryResultList) {
      Object[] obj = (Object[]) object;
      CustomRevisionEntity ri = (CustomRevisionEntity) obj[1];
      Company company = (Company) obj[0];
      revisions.add(companyRepository.findRevision(company.getId(), ri.getId()).get());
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
  public List<Action> getDeletedActions(Long entityId, Integer revisionNumber) {
    List<Action> actions = new ArrayList<Action>();

    Revision revision = companyRepository.findRevisions(entityId).stream().filter(rev ->
            (rev.getMetadata().getRevisionType().name().equals("UPDATE")))
        .reduce((first, second) -> second).get();

    Company company = (Company) revision.getEntity();
    for (Action action : company.getActions()) {
      Revision<Integer, Action> lastRemovedAction = actionRepository.findRevision(action.getId(),
          revisionNumber).get();
      actions.add(lastRemovedAction.getEntity());
    }

    return actions;
  }

  @Override
  public List<CoInvestor> getRemovedCoInvestors(Long companyId, Integer revisionNumber) {
    List<CoInvestor> coInvestors = new ArrayList<CoInvestor>();

    Revision revision = companyRepository.findRevisions(companyId).stream().filter(rev ->
            (rev.getMetadata().getRevisionType().name().equals("UPDATE")))
        .reduce((first, second) -> second).get();

    Company company = (Company) revision.getEntity();
    for (CoInvestor coInvestor : company.getCoInvestors()) {
      Revision<Integer, CoInvestor> lastRemovedCoInvestor = coInvestorRepository.findRevision(
          coInvestor.getId(), revisionNumber).get();
      coInvestors.add(lastRemovedCoInvestor.getEntity());
    }

    return coInvestors;
  }

  // this method retrieves the latest updated version of a company if it has been deleted
  @Override
  public Company findCompanyAtSpecificRevision(Long companyId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return (Company) auditReader.createQuery().forRevisionsOfEntity(Company.class, true, false)
        .add(AuditEntity.id().eq(companyId))
        .add(AuditEntity.revisionNumber().le(revisionId))
        .addOrder(AuditEntity.revisionNumber().desc())
        .setMaxResults(1)
        .getSingleResult();
  }

  @Override
  public List findCompanyActionsAtSpecificRevision(Long companyId, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(Action.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("company_id").eq(companyId)))
        .getResultList();
  }

  public List findCompanyCaptableInfosAtSpecificRevision(Long capitalizationId,
      Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery()
        .forRevisionsOfEntity(CapTable.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("capitalization_id").eq(capitalizationId)))
        .getResultList();
  }

  public List findCompanyMeetingsByCategoryAtSpecificRevision(Long companyId,
      Long meetingCategory_id, Integer revisionId) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(Meeting.class, true, false)
        .add(AuditEntity.and(
            AuditEntity.revisionNumber().maximize().add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.and(AuditEntity.property("company_id").eq(companyId),
                AuditEntity.property("meetingCategory_id").eq(meetingCategory_id))))
        .getResultList();
  }

  public List findAllEventsByCompanyAndCaptableNameAtSpecificRevision(
      Integer revisionId, Long captableId, String name) {
    AuditReader auditReader = AuditReaderFactory.get(this.entityManager);
    return auditReader.createQuery().forRevisionsOfEntity(ShareholdingEvent.class, true, false)
        .add(AuditEntity.and(AuditEntity.revisionNumber().maximize()
                .add(AuditEntity.revisionNumber().le(revisionId))
                .computeAggregationInInstanceContext(),
            AuditEntity.property("capTable_id").eq(captableId)))
        .getResultList();
  }

}
