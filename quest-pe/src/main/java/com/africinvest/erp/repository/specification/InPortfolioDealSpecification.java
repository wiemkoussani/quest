package com.africinvest.erp.repository.specification;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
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
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class InPortfolioDealSpecification implements FilterSpecification<Deal> {

  AIUser currentUser;
  List<Long> sectors;
  List<Long> funds;
  List<Office> offices;
  List<Long> locations;
  Date startInvestDate;
  Date endInvestDate;
  Date startExitDate;
  Date endExitDate;
  List<Long> africinvestSectors;
  private IWorkflowService workflowService;
  private String displayedFollowOn;
  private String portfolioType;


  @Override
  public Predicate toFilterPredicate(Root<Deal> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  public Predicate toCustomPredicate(Root<Deal> root, AbstractQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    predicateList.add(builder.equal(root.get("disabled"), builder.literal(false)));
    Join<Deal, InvestmentTypeParameter> investmentTypeParameterJoin = root.join(
        "investmentTypeParameter", JoinType.LEFT);

    if (this.displayedFollowOn.equals("false")) {
      predicateList.add(builder.notEqual(investmentTypeParameterJoin.get("investmentType"),
          DealTypeEnum.FOLLOWONINV));
    }

    List<String> status = new ArrayList<String>();
    if (portfolioType.equals("all")) {
      List<Status> statuses = workflowService.getAllPortfolioAndExitedStatus();
      for (Status stat : statuses) {
        status.add(stat.getLabel());
      }
    }
    if (portfolioType.equals("inPortfolio") || portfolioType.equals("exited")) {
      List<Status> statuses = workflowService.getPortfolioOrExitedStatus(portfolioType);
      for (Status stat : statuses) {
        status.add(stat.getLabel());
      }
    }
    Join<Deal, DynamicLifeCycle> lifeCycle = root.join("dynamicLifeCycle");
    Join<DynamicLifeCycle, WorkflowInstance> workflowInstance = lifeCycle.join("workflowInstance");
    Join<WorkflowInstance, Status> dealStatus = workflowInstance.join("currentStatus");

    Predicate dealStatusPredicate = dealStatus.get("label").in(status);
    Predicate dealNonNullRelatedFundPredicate = builder.isNotNull(root.join("firstInvestment", JoinType.LEFT).get("investmentEntity"));
    predicateList.add(builder.and(dealStatusPredicate, dealNonNullRelatedFundPredicate));

    predicateList.add(createAccessRightsPredicate(root, query, builder));

    if (!africinvestSectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Parameter> sector = companies.join("africinvestSector");
      predicateList.add(sector.get("id").in(africinvestSectors));
    }
    if (!offices.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Office> officeInCharge = companies.join("office");
      List<Long> officeIds = offices.stream().map(Office::getId).toList();
      predicateList.add(officeInCharge.get("id").in(officeIds));
    }
    if (!locations.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Location> country = companies.join("country");
      predicateList.add(country.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, GICS> sector = companies.join("sectors");
      predicateList.add(sector.get("id").in(sectors));
    }
    if (!funds.isEmpty()) {
      predicateList.add(createFundPredicate(funds, root, builder));
    }
    if (startInvestDate != null) {
      Join<Deal, Company> companies = root.join("company");
      predicateList.add(builder.greaterThanOrEqualTo(root.<Date>get("investmentDate"), startInvestDate));
    }
    if (endInvestDate != null) {
      Join<Deal, Company> companies = root.join("company");
      predicateList.add(builder.lessThanOrEqualTo(root.<Date>get("investmentDate"), endInvestDate));
    }
    if (startExitDate != null) {
      Join<Deal, Company> companies = root.join("company");
      predicateList.add(builder.greaterThanOrEqualTo(root.<Date>get("exitValoDate"), startExitDate));
    }
    if (endExitDate != null) {
      Join<Deal, Company> companies = root.join("company");
      predicateList.add(builder.lessThanOrEqualTo(root.<Date>get("exitValoDate"), endExitDate));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

  private Predicate createFundPredicate(List<Long> funds, Root<Deal> root, CriteriaBuilder criteriaBuilder) {
    Join<Fund, Deal> fstInvestment = root.join("firstInvestment", JoinType.LEFT)
        .join("investmentEntity", JoinType.LEFT);
    Join<Fund, Deal> sndInvestment = root.join("coInvestments", JoinType.LEFT)
        .join("investmentEntity", JoinType.LEFT);
    return criteriaBuilder.or(fstInvestment.get("id").in(funds), sndInvestment.get("id").in(funds));
  }


  public Predicate createAccessRightsPredicate(Root<Deal> root, AbstractQuery<?> query, CriteriaBuilder builder) {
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
    Subquery<Long> publicDealSubQuery = generatePublicDealSubQuery(query, builder, publicConfigRoot);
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

    Subquery<Long> blacklistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfigRoot = blacklistSubQuery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> blackListJoin = roleConfigRoot.join("blackListUsers");
    blacklistSubQuery.select(blackListJoin.get("id"));
    Predicate configPredicate = builder.equal(configurationRoot.get("id"), roleConfigRoot.get("id"));
    blacklistSubQuery.where(configPredicate);

    Expression<Long> currentUserIdExpr = builder.literal(currentUser.getId());
    Predicate nonBlacklistedPredicate = builder.not(currentUserIdExpr.in(blacklistSubQuery));

    userSubQuery.where(builder.and(idPredicate, nonBlacklistedPredicate));
    return userSubQuery;
  }

}
