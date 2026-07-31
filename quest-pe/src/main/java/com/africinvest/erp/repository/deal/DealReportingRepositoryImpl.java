package com.africinvest.erp.repository.deal;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQueryWithBlackList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.deal.ExitTerm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

@Repository
public class DealReportingRepositoryImpl implements DealReportingRepository {

  @PersistenceContext
  private EntityManager entityManager;

  @Autowired
  private SessionBean sessionBean;

  @Autowired
  @Lazy
  private IWorkflowService workflowService;

  @Autowired
  private DealVisibilityRepository dealVisibilityRepository;


  @Override
  public ResultListWrapper<Deal> calculateReportingFilteredDeals(List<Long> funds,
      List<Long> companies,
      List<Long> locations, List<Long> officeInCharge, List<String> status, List<Long> sectors,
      List<Long> operationTypes, boolean includePipelineDeals, List<String> investementRanges,
      Date startInvestDate, Date endInvestDate, Date startExitDate, Date endExitDate,
      List<String> eAndsCategories, List<String> exitTypes) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Deal> query = criteriaBuilder.createQuery(Deal.class);
    query.distinct(true);
    Root<Deal> root = query.from(Deal.class);
    root.fetch("company");
    List<Predicate> criteria = new ArrayList<Predicate>();

    criteria.add(criteriaBuilder.equal(root.get("disabled"), criteriaBuilder.literal(false)));
    criteria.add(createStatusPredicate(status, includePipelineDeals, root));

    criteria.addAll(createCompanyDatesPredicates(startInvestDate, endInvestDate, startExitDate, endExitDate, root, criteriaBuilder));

    if (!eAndsCategories.isEmpty()) {
      Join<Deal, Parameter> dealParameterJoin = root.join("company");
      Join<Parameter, Company> companyParameterJoin = dealParameterJoin.join("eAndgCategory");
      criteria.add(companyParameterJoin.get("value").in(eAndsCategories));

    }

    if (!exitTypes.isEmpty()) {
      Join<Deal, ExitTerm> dealExitTermJoin = root.join("exitTerm");
      Join<ExitTerm, Parameter> dealCompanyJoin = dealExitTermJoin.join("exitType");
      criteria.add(dealCompanyJoin.get("value").in(eAndsCategories));

    }

    if (!investementRanges.isEmpty()) {
      Join<Deal, Parameter> investementRange = root.join("investmentRange");
      criteria.add(investementRange.get("value").in(investementRanges));
    }

    if (!funds.isEmpty()) {
      Join<Fund, Deal> fstInvestment = root.join("firstInvestment", JoinType.LEFT)
          .join("investmentEntity",
              JoinType.LEFT);
      criteria.add(fstInvestment.get("id").in(funds));
    }

    if (!companies.isEmpty()) {
      Join<Deal, Company> company = root.join("company");
      criteria.add(company.get("id").in(companies));
    }

    if (!locations.isEmpty()) {
      Join<Deal, Company> dealCompanies = root.join("company");
      Join<Company, Location> country = dealCompanies.join("country");
      criteria.add(country.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Deal, Company> dealCompanies = root.join("company");
      Join<Company, GICS> sector = dealCompanies.join("sectors");
      criteria.add(sector.get("id").in(sectors));
    }

    if (!officeInCharge.isEmpty()) {
      Join<Deal, Company> dealCompanies = root.join("company");
      Join<Company, Office> office = dealCompanies.join("office");
      criteria.add(office.get("id").in(officeInCharge));
    }

    if (!operationTypes.isEmpty()) {
      Join<Parameter, Deal> operationType = root.join("operationType", JoinType.LEFT);
      criteria.add(operationType.get("id").in(operationTypes));
    }

    Predicate accessPredicate = createAccessPredicate(root, criteriaBuilder);
    criteria.add(accessPredicate);

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Deal> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<Deal>(count, typedQuery.getResultList());
  }

  public List<Predicate> createCompanyDatesPredicates(Date startInvestDate, Date endInvestDate, Date startExitDate, Date endExitDate,
      Root<Deal> root,
      CriteriaBuilder criteriaBuilder) {

    List<Predicate> criteria = new ArrayList<>();
    if (startInvestDate != null || endInvestDate != null || startExitDate != null
        || endExitDate != null) {
      Join<Deal, Company> dealCompanyJoin = root.join("company");
      if (startInvestDate != null) {
        criteria.add(
            criteriaBuilder.greaterThanOrEqualTo(dealCompanyJoin.<Date>get("investmentDate"),
                startInvestDate));
      }
      if (endInvestDate != null) {
        criteria.add(criteriaBuilder.lessThanOrEqualTo(dealCompanyJoin.<Date>get("investmentDate"),
            endInvestDate));
      }
      if (startExitDate != null) {
        criteria.add(criteriaBuilder.greaterThanOrEqualTo(dealCompanyJoin.<Date>get("exitValoDate"),
            startExitDate));
      }
      if (endExitDate != null) {
        criteria.add(criteriaBuilder.lessThanOrEqualTo(dealCompanyJoin.<Date>get("exitValoDate"),
            endExitDate));
      }
    }
    return criteria;
  }

  public Predicate createStatusPredicate(List<String> status, boolean includePipelineDeals, Root<Deal> root) {
    if (status.isEmpty()) {
      status.addAll(getStatusLabels(includePipelineDeals));
    }
    Join<Deal, DynamicLifeCycle> lifeCycle = root.join("dynamicLifeCycle");
    Join<DynamicLifeCycle, WorkflowInstance> workflowInstance = lifeCycle.join("workflowInstance");
    Join<WorkflowInstance, Status> dealStatus = workflowInstance.join("currentStatus");
    Predicate statusPredicate = dealStatus.get("label").in(status);
    return statusPredicate;
  }

  public Predicate createAccessPredicate(Root<Deal> root, CriteriaBuilder criteriaBuilder) {
    AIUser currentUser = sessionBean.getUser();

    Path<AIUser> confidential = root.get("confidential");
    Predicate publicDealPredicat = criteriaBuilder.equal(confidential,
        criteriaBuilder.literal(false));
    Predicate privateDealPredicat = criteriaBuilder.equal(confidential,
        criteriaBuilder.literal(true));

    Join<Deal, DynamicDealTeam> dynamicDealTeamJoin = root.join("dynamicDealTeam", JoinType.LEFT);
    Join<DynamicDealTeam, TeamMemberInstance> teamMemberJoin = dynamicDealTeamJoin.join(
        "teamMembers",
        JoinType.LEFT);
    Path<AIUser> concreteUser = teamMemberJoin.get("concreteUser");
    Predicate userPredicate = criteriaBuilder.equal(concreteUser.get("id"), currentUser.getId());

    Predicate accessPredicate = criteriaBuilder.or(publicDealPredicat,
        criteriaBuilder.and(privateDealPredicat, userPredicate));
    return accessPredicate;
  }

  public List<String> getStatusLabels(boolean includePipelineDeals) {
    List<String> statuses = new ArrayList<>();
    if (includePipelineDeals) {
      statuses.addAll(workflowService.getAllPipelineStatus().stream().map(Status::getLabel).collect(Collectors.toList()));
    }
    statuses.addAll(workflowService.getAllPortfolioAndExitedStatus().stream().map(Status::getLabel).collect(Collectors.toList()));
    return statuses;
  }

  @Override
  public ResultListWrapper<Deal> findReportingFilteredDeals(List<Long> funds, List<Long> companies,
      List<Long> locations, List<Long> officeInCharge, List<String> status, List<Long> sectors,
      List<Long> operationTypes, boolean includePipelineDeals) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Deal> query = criteriaBuilder.createQuery(Deal.class);
    query.distinct(true);
    Root<Deal> root = query.from(Deal.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    criteria.add(criteriaBuilder.equal(root.get("disabled"), criteriaBuilder.literal(false)));

    criteria.add(createStatusPredicate(status, includePipelineDeals, root));

    if (!funds.isEmpty()) {
      Join<Fund, Deal> fstInvestment = root.join("firstInvestment", JoinType.LEFT)
          .join("investmentEntity",
              JoinType.LEFT);
      criteria.add(fstInvestment.get("id").in(funds));
    }

    if (!companies.isEmpty()) {
      Join<Deal, Company> company = root.join("company");
      criteria.add(company.get("id").in(companies));
    }

    if (!locations.isEmpty()) {
      Join<Deal, Company> dealCompanies = root.join("company");
      Join<Company, Location> country = dealCompanies.join("country");
      criteria.add(country.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Deal, Company> dealCompanies = root.join("company");
      Join<Company, GICS> sector = dealCompanies.join("sectors");
      criteria.add(sector.get("id").in(sectors));
    }

    if (!officeInCharge.isEmpty()) {
      Join<Deal, Company> dealCompanies = root.join("company");
      Join<Company, Office> office = dealCompanies.join("office");
      criteria.add(office.get("id").in(officeInCharge));
    }

    if (!operationTypes.isEmpty()) {
      Join<Parameter, Deal> operationType = root.join("operationType", JoinType.LEFT);
      criteria.add(operationType.get("id").in(operationTypes));
    }

    Predicate roleBasedAcessPredicate = createRoleBasedAcessPredicate(root, criteriaBuilder, query);

    criteria.add(roleBasedAcessPredicate);

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Deal> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<Deal>(count, typedQuery.getResultList());
  }

  public Predicate createRoleBasedAcessPredicate(Root<Deal> root, CriteriaBuilder criteriaBuilder, CriteriaQuery<Deal> query) {
    AIUser currentUser = sessionBean.getUser();

    Path<AIUser> confidential = root.get("confidential");
    Predicate publicDealPredicate = criteriaBuilder.equal(confidential,
        criteriaBuilder.literal(false));
    Predicate privateDealPredicate = criteriaBuilder.equal(confidential,
        criteriaBuilder.literal(true));

    Join<AIUser, Deal> dealOwner = root.join("dealOwners", JoinType.LEFT);
    Predicate dealOwnerPredicate = criteriaBuilder.equal(dealOwner.get("id"), currentUser.getId());

    Predicate canViewPrivateDeal = createCanViewPrivateDeal(query, criteriaBuilder, currentUser, root);

    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = getEmptyConfigSubquery(
        query, criteriaBuilder, currentUser, root);

    Predicate isSuperAdminPredicate = createIsSuperAdminPredicate(query, criteriaBuilder, currentUser);

    Predicate canViewPublicDeal = createCanViewPublicDeal(query, criteriaBuilder, root);

    Predicate roleBasedAcessPredicate = criteriaBuilder.or(
        criteriaBuilder.and(publicDealPredicate, canViewPublicDeal),
        criteriaBuilder.and(privateDealPredicate,
            criteriaBuilder.or(isSuperAdminPredicate, dealOwnerPredicate,
                canViewPrivateDeal,
                criteriaBuilder.exists(emptySubqueryConfig))));
    return roleBasedAcessPredicate;
  }

  public Predicate createCanViewPrivateDeal(CriteriaQuery<Deal> query, CriteriaBuilder criteriaBuilder, AIUser currentUser,
      Root<Deal> root) {
    Subquery<RoleBasedAccessConfiguration> subqueryDealConfig = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> dealConfigurationRoot = subqueryDealConfig
        .from(RoleBasedAccessConfiguration.class);
    subqueryDealConfig.select(dealConfigurationRoot.get("id"));
    Predicate dealConfigIsViewPredicate = criteriaBuilder
        .equal(dealConfigurationRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicDealConfig = dealConfigurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Deal, DynamicRoleBasedAccessConfiguration> configDeal = dynamicDealConfig.join(
        "relatedDeal");
    Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, criteriaBuilder,
        dealConfigurationRoot, currentUser);
    subqueryDealConfig.where(
        criteriaBuilder.and(dealConfigIsViewPredicate, criteriaBuilder.exists(userSubQuery),
            criteriaBuilder.equal(configDeal.get("id"), root.get("id"))));

    Predicate canViewPrivateDeal = criteriaBuilder.exists(subqueryDealConfig);
    return canViewPrivateDeal;
  }

  public Predicate createCanViewPublicDeal(CriteriaQuery<Deal> query, CriteriaBuilder criteriaBuilder, Root<Deal> root) {
    Subquery<RoleBasedAccessConfiguration> publicSubQuery = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> publicConfigRoot = publicSubQuery
        .from(RoleBasedAccessConfiguration.class);
    publicSubQuery.select(publicConfigRoot.get("id"));

    Predicate publicConfigIsViewPredicate = criteriaBuilder.equal(
        publicConfigRoot.<OperationTypeEnum>get("operation"),
        OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> publicDynamicConfig = publicConfigRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Deal, DynamicRoleBasedAccessConfiguration> publicConfigDeal = publicDynamicConfig.join(
        "relatedDeal");
    Subquery<Long> publicDealSubQuery = dealVisibilityRepository.generatePublicDealSubQuery(query, criteriaBuilder,
        publicConfigRoot);
    publicSubQuery.where(
        criteriaBuilder.and(criteriaBuilder.exists(publicDealSubQuery), publicConfigIsViewPredicate,
            criteriaBuilder.equal(publicConfigDeal.get("id"), root.get("id"))));

    Predicate canViewPublicDeal = criteriaBuilder.exists(publicSubQuery);
    return canViewPublicDeal;
  }

  public Predicate createIsSuperAdminPredicate(CriteriaQuery<Deal> query, CriteriaBuilder criteriaBuilder, AIUser currentUser) {
    Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
    Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
    superAdminSubQuery.select(superAdmin.get("id"));
    Predicate idPredicate = criteriaBuilder.equal(superAdmin.get("id"), currentUser.getId());
    Predicate superAdminPredicate = criteriaBuilder.equal(superAdmin.get("superAdmin"),
        criteriaBuilder.literal(true));
    superAdminSubQuery.where(criteriaBuilder.and(idPredicate, superAdminPredicate));

    Predicate isSuperAdminPredicate = criteriaBuilder.exists(superAdminSubQuery);
    return isSuperAdminPredicate;
  }

  public Subquery<RoleBasedAccessConfiguration> getEmptyConfigSubquery(CriteriaQuery<Deal> query,
      CriteriaBuilder criteriaBuilder, AIUser currentUser, Root<Deal> root) {
    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> emptyConfigurationRoot = emptySubqueryConfig
        .from(RoleBasedAccessConfiguration.class);
    emptySubqueryConfig.select(emptyConfigurationRoot.get("id"));

    Predicate emptyConfigIsViewPredicate = criteriaBuilder
        .equal(emptyConfigurationRoot.<OperationTypeEnum>get("operation"), OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> emptyDynamicConfig = emptyConfigurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Deal, DynamicRoleBasedAccessConfiguration> emptyConfigDeal = emptyDynamicConfig.join(
        "relatedDeal");
    Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQueryWithBlackList(query,
        criteriaBuilder,
        emptyConfigurationRoot, currentUser);
    emptySubqueryConfig.where(criteriaBuilder.and(criteriaBuilder.exists(emptyUserSubQuery),
        emptyConfigIsViewPredicate, criteriaBuilder.equal(emptyConfigDeal.get("id"), root.get("id"))));
    return emptySubqueryConfig;
  }


}
