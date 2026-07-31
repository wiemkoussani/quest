package com.africinvest.erp.repository.specification;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.deal.FollowOnDeal;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class DealSpecification implements FilterSpecification<Deal> {

  private AIUser currentUser;
  private String dealType;
  private List<Long> funds;
  private List<Long> sectors;
  private List<Long> locations;
  private List<String> status;
  private List<Long> offices;
  private List<Long> dealTemperature;
  private List<Long> africinvestSector;
  private IWorkflowService workflowService;
  private String displayedFollowOn;
  private Boolean hasFund;


  public DealSpecification(String dealType, String displayedFollowOn,
      IWorkflowService workflowService, List<Long> funds, AIUser currentUser) {
    this.currentUser = currentUser;
    this.dealType = dealType;
    this.displayedFollowOn = displayedFollowOn;
    this.funds = funds;
    this.sectors = new ArrayList<>();
    this.locations = new ArrayList<>();
    this.status = new ArrayList<>();
    this.offices = new ArrayList<>();
    this.dealTemperature = new ArrayList<>();
    this.africinvestSector = new ArrayList<>();
    this.workflowService = workflowService;

  }

  public DealSpecification(AIUser currentUser, String dealType, List<Long> funds,
      List<Long> sectors,
      List<Long> locations, List<String> dealStatus, List<Long> officeInCharge,
      List<Long> dealTemperature,
      List<Long> africinvestSector, IWorkflowService workflowService, String displayedFollowOn) {
    this.currentUser = currentUser;
    this.dealType = dealType;
    this.funds = funds;
    this.sectors = sectors;
    this.locations = locations;
    this.status = dealStatus;
    this.offices = officeInCharge;
    this.dealTemperature = dealTemperature;
    this.africinvestSector = africinvestSector;
    this.workflowService = workflowService;
    this.displayedFollowOn = displayedFollowOn;
  }

  public DealSpecification(AIUser currentUser, String displayedFollowOn, String dealType, IWorkflowService workflowService,
      Boolean hasFund) {
    this.currentUser = currentUser;
    this.dealType = dealType;
    this.hasFund = hasFund;
    this.funds = new ArrayList<>();
    this.sectors = new ArrayList<>();
    this.locations = new ArrayList<>();
    this.status = new ArrayList<>();
    this.offices = new ArrayList<>();
    this.dealTemperature = new ArrayList<>();
    this.africinvestSector = new ArrayList<>();
    this.workflowService = workflowService;
    this.displayedFollowOn = displayedFollowOn;
  }

  @Override
  public Predicate toFilterPredicate(Root<Deal> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  public Predicate toCustomPredicate(Root<Deal> root, AbstractQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> filterPredicateList = new ArrayList<>();

    filterPredicateList.add(builder.equal(root.get("disabled"), builder.literal(false)));
    Join<Deal, InvestmentTypeParameter> investmentTypeParameterJoin = root.join(
        "investmentTypeParameter", JoinType.LEFT);

    if (displayedFollowOn.equals("false")) {
      filterPredicateList
          .add(builder.notEqual(investmentTypeParameterJoin.get("investmentType"),
              DealTypeEnum.FOLLOWONINV));
    }

    if (!offices.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Office> officeInCharge = companies.join("office");
      filterPredicateList.add(officeInCharge.get("id").in(offices));
    }

    Predicate filterPipalineAndPortfolioPredicate = createPipelineAndPortfolioStatusPredicate(root, builder);
    filterPredicateList.add(filterPipalineAndPortfolioPredicate);

    if (!locations.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");

      // Some parts of the app store/filter country as Company.country (pipeline),
      // others via Company.fullAddress.country (grid/search). Accept either.
      Join<Company, Location> companyCountry = companies.join("country", JoinType.LEFT);

      Join<Company, Address> fullAddress = companies.join("fullAddress", JoinType.LEFT);
      Join<Address, Location> fullAddressCountry = fullAddress.join("country", JoinType.LEFT);

      // Some screens use operational geographies (countries of operations) for region/country columns.
      Join<Company, Location> operationCountry = companies.join("countriesOfOperations", JoinType.LEFT);

      filterPredicateList.add(
          builder.or(
              companyCountry.get("id").in(locations),
              fullAddressCountry.get("id").in(locations),
              operationCountry.get("id").in(locations)
          )
      );
    }

    if (!sectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company", JoinType.LEFT);
      Join<Company, GICS> sector = companies.join("sectors", JoinType.LEFT);
      Predicate sectorPredicate = sector.get("id").in(sectors);

      Join<Company, GICS> companySector = companies.join("companySector", JoinType.LEFT);
      Predicate companySectorPredicate = companySector.get("id").in(sectors);

      Join<Company, GICS> companySecondarySector = companies.join("companyGroupIndustry", JoinType.LEFT);
      Predicate companySecondarySectorPredicate = companySecondarySector.get("id").in(sectors);
      Predicate companyPrimaryOrSecondarySectorPredicate = builder.or(companySectorPredicate, companySecondarySectorPredicate);

      filterPredicateList.add(builder.or(sectorPredicate, companyPrimaryOrSecondarySectorPredicate));
    }

    if (!funds.isEmpty()) {
      Join<Fund, Deal> fstInvestment = root.join("firstInvestment", JoinType.LEFT)
          .join("investmentEntity",
              JoinType.LEFT);
      Join<Fund, Deal> sndInvestment = root.join("coInvestments", JoinType.LEFT)
          .join("investmentEntity",
              JoinType.LEFT);
      filterPredicateList.add(
          builder.or(fstInvestment.get("id").in(funds), sndInvestment.get("id").in(funds)));
    }
    Subquery<Long> subquery = query.subquery(Long.class);
    Root<FollowOnDeal> followOnDealRoot = subquery.from(FollowOnDeal.class);
    subquery.select(followOnDealRoot.get("id"));
    Join FollowOnDealDeal = followOnDealRoot.join("parentDeal");
    subquery.where(createAccessRightsPredicate(FollowOnDealDeal, subquery, builder));
    filterPredicateList.add(
        builder.or(createAccessRightsPredicate(root, query, builder), root.get("id").in(subquery)));

    if (!dealTemperature.isEmpty()) {
      Join<Deal, OrderedParameter> temperature = root.join("hotDeal");
      filterPredicateList.add(temperature.get("id").in(dealTemperature));
    }

    if (africinvestSector != null && !africinvestSector.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Parameter> sector = companies.join("africinvestSector");
      filterPredicateList.add(sector.get("id").in(africinvestSector));
    }

    if (hasFund != null) {
      Predicate hasFund = builder.isNotNull(root.join("firstInvestment", JoinType.LEFT)
          .join("investmentEntity",
              JoinType.LEFT));
      filterPredicateList.add(hasFund);
    }

    Predicate filterPredicate = builder.and(filterPredicateList.toArray(new Predicate[0]));
    return filterPredicate;
  }
  public Predicate createPipelineAndPortfolioStatusPredicate(Root<Deal> root, CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<>();

    // ---------------------------
    // 1. Resolve pipeline statuses
    // ---------------------------
    List<String> pipelineStatusLabels = new ArrayList<>();

    if (status == null || status.isEmpty()) {

      if (dealType.equalsIgnoreCase("dead")) {
        pipelineStatusLabels = workflowService.getAllDeadStatus()
                .stream()
                .map(Status::getLabel)
                .toList();

      } else if (dealType.equalsIgnoreCase("active")) {
        pipelineStatusLabels = workflowService.getAllPipelineStatusExcludeDeadStatus()
                .stream()
                .map(Status::getLabel)
                .toList();

      } else {
        pipelineStatusLabels = workflowService.getAllPipelineStatus()
                .stream()
                .map(Status::getLabel)
                .toList();
      }

    } else {
      pipelineStatusLabels = new ArrayList<>(status);
    }

    // ---------------------------
    // 2. Pipeline predicate
    // ---------------------------
    Join<Deal, DynamicLifeCycle> lifeCycle = root.join("dynamicLifeCycle");
    Join<DynamicLifeCycle, WorkflowInstance> workflowInstance = lifeCycle.join("workflowInstance");
    Join<WorkflowInstance, Status> dealStatus = workflowInstance.join("currentStatus");

    if (!pipelineStatusLabels.isEmpty()) {
      predicateList.add(dealStatus.get("label").in(pipelineStatusLabels));
    }

    // ---------------------------
    // 3. Portfolio statuses (unchanged logic)
    // ---------------------------
    List<String> portfolioStatusLabels = new ArrayList<>();

    if (dealType.equals("all")) {
      portfolioStatusLabels = workflowService.getAllPortfolioAndExitedStatus()
              .stream()
              .map(Status::getLabel)
              .toList();
    }

    Join<Deal, DynamicLifeCycle> lifeCyclePortfolio = root.join("dynamicLifeCycle");
    Join<DynamicLifeCycle, WorkflowInstance> workflowInstancePortfolio = lifeCyclePortfolio.join("workflowInstance");
    Join<WorkflowInstance, Status> dealStatusPortfolio = workflowInstancePortfolio.join("currentStatus");

    Predicate dealStatusPredicate = dealStatusPortfolio.get("label").in(portfolioStatusLabels);

    Predicate dealNullRelatedFundPredicate =
            builder.isNull(root.join("firstInvestment", JoinType.LEFT).get("investmentEntity"));

    Predicate dealStatusInPortfolioAndNullFund =
            builder.and(dealStatusPredicate, dealNullRelatedFundPredicate);

    predicateList.add(dealStatusInPortfolioAndNullFund);

    // ---------------------------
    // 4. Final OR combination
    // ---------------------------
    return predicateList.isEmpty()
            ? builder.and()
            : builder.or(predicateList.toArray(new Predicate[0]));
  }

  private Predicate createAccessRightsPredicate(From root, AbstractQuery<?> query,
      CriteriaBuilder builder) {

    Path<AIUser> confidential = root.get("confidential");
    Predicate publicDealPredicate = builder.equal(confidential, builder.literal(false));
    Predicate privateDealPredicate = builder.equal(confidential, builder.literal(true));

    Join<AIUser, Deal> dealOwner = root.join("dealOwners", JoinType.LEFT);
    Predicate dealOwnerPredicate = builder.equal(dealOwner.get("id"), currentUser.getId());

    Subquery<RoleBasedAccessConfiguration> subqueryDealConfig = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> dealConfigurationRoot = subqueryDealConfig
        .from(RoleBasedAccessConfiguration.class);
    subqueryDealConfig.select(dealConfigurationRoot.get("id"));

    Predicate dealConfigIsViewPredicate = builder.equal(
        dealConfigurationRoot.<OperationTypeEnum>get("operation"),
        OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicDealConfig = dealConfigurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Deal, DynamicRoleBasedAccessConfiguration> configDeal = dynamicDealConfig.join(
        "relatedDeal");
    Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, builder,
        dealConfigurationRoot, currentUser);
    subqueryDealConfig.where(
        builder.and(dealConfigIsViewPredicate, builder.exists(userSubQuery),
            builder.equal(configDeal.get("id"), root.get("id"))));
    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> emptyConfigurationRoot = emptySubqueryConfig
        .from(RoleBasedAccessConfiguration.class);
    emptySubqueryConfig.select(emptyConfigurationRoot.get("id"));

    Predicate emptyConfigIsViewPredicate = builder.equal(
        emptyConfigurationRoot.<OperationTypeEnum>get("operation"),
        OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> emptyDynamicConfig = emptyConfigurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Deal, DynamicRoleBasedAccessConfiguration> emptyConfigDeal = emptyDynamicConfig.join(
        "relatedDeal");
    Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQuery(query, builder,
        emptyConfigurationRoot, currentUser);
    emptySubqueryConfig.where(
        builder.and(builder.exists(emptyUserSubQuery), emptyConfigIsViewPredicate,
            builder.equal(emptyConfigDeal.get("id"), root.get("id"))));
    Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
    Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
    superAdminSubQuery.select(superAdmin.get("id"));
    Predicate idPredicate = builder.equal(superAdmin.get("id"), currentUser.getId());
    Predicate superAdminPredicate = builder.equal(superAdmin.get("superAdmin"),
        builder.literal(true));
    superAdminSubQuery.where(builder.and(idPredicate, superAdminPredicate));

    Subquery<RoleBasedAccessConfiguration> publicSubQuery = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> publicConfigRoot = publicSubQuery
        .from(RoleBasedAccessConfiguration.class);
    publicSubQuery.select(publicConfigRoot.get("id"));

    Predicate publicConfigIsViewPredicate = builder.equal(
        publicConfigRoot.<OperationTypeEnum>get("operation"),
        OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> publicDynamicConfig = publicConfigRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Deal, DynamicRoleBasedAccessConfiguration> publicConfigDeal = publicDynamicConfig.join(
        "relatedDeal");
    Subquery<Long> publicDealSubQuery = generatePublicDealSubQuery(query, builder,
        publicConfigRoot);
    publicSubQuery.where(
        builder.and(builder.exists(publicDealSubQuery), publicConfigIsViewPredicate,
            builder.equal(publicConfigDeal.get("id"), root.get("id"))));

    Predicate predicate = builder.or(
        builder.and(publicDealPredicate, builder.exists(publicSubQuery)),
        builder.and(privateDealPredicate,
            builder.or(builder.exists(superAdminSubQuery), dealOwnerPredicate,
                builder.exists(subqueryDealConfig), builder.exists(emptySubqueryConfig))));
    return predicate;


  }


  private Subquery<Long> generatePublicDealSubQuery(AbstractQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot) {
    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    // Subquery to get blacklisted user IDs
    Subquery<Long> blacklistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfigRoot = blacklistSubQuery.from(
        RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> blackListJoin = roleConfigRoot.join("blackListUsers");
    blacklistSubQuery.select(blackListJoin.get("id"));
    Predicate configPredicate = builder.equal(configurationRoot.get("id"), roleConfigRoot.get("id"));
    blacklistSubQuery.where(configPredicate);

    // Check if current user's ID is NOT in the blacklist
    Expression<Long> currentUserIdExpr = builder.literal(currentUser.getId());
    Predicate nonBlacklistedPredicate = builder.not(currentUserIdExpr.in(blacklistSubQuery));

    userSubQuery.where(builder.and(idPredicate, nonBlacklistedPredicate));
    return userSubQuery;
  }

}