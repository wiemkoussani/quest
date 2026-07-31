package com.africinvest.erp.repository.deal;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQueryWithBlackList;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicLifeCycle;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.workflow.StatusDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Pageable;

@SuppressWarnings("unused")
@RequiredArgsConstructor
public class DealRepositoryImpl implements DealRepositoryCustom {

  @PersistenceContext
  private final EntityManager entityManager;

  private final SessionBean sessionBean;

  @Lazy
  private final IWorkflowService workflowService;

  private final StatusRepository statusRepository;

  @Lazy
  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  private final DealVisibilityRepository dealVisibilityRepository;


  @SuppressWarnings("Duplicates")
  @Override
  public ResultListWrapper<Deal> findFilteredDealsByStatusAndWorkflowCluster(
      Long workflowDefinitionId,
      StatusDto status, List<Long> sectors, List<Long> funds, List<Long> offices,
      List<Long> locations,
      List<Long> dealTemperature, Byte isCombineDealsMode, Byte isSynonymsMode, Pageable pageable,
      boolean isPageable) {

    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Deal> query = criteriaBuilder.createQuery(Deal.class);
    Root<Deal> root = query.from(Deal.class);
    query.distinct(true);
    List<Predicate> criteria = new ArrayList<Predicate>();

    if (!offices.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Office> officeInCharge = companies.join("office");
      criteria.add(officeInCharge.get("id").in(offices));
    }
    criteria.addAll(createWorkflowPredicate(workflowDefinitionId, status, isCombineDealsMode, isSynonymsMode, root, criteriaBuilder));
    if (!locations.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Location> country = companies.join("country");
      criteria.add(country.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, GICS> sector = companies.join("sectors");
      criteria.add(sector.get("id").in(sectors));
    }

    if (!funds.isEmpty()) {

      criteria.add(createFundPredicate(funds, root, criteriaBuilder));
    }
    if (!dealTemperature.isEmpty()) {
      Join<Deal, OrderedParameter> temperature = root.join("hotDeal");
      criteria.add(temperature.get("id").in(dealTemperature));
    }

    AIUser currentUser = sessionBean.getUser();

    criteria.add(createCanAccessDeal(root, criteriaBuilder, currentUser, query));
    Join<Deal, InvestmentTypeParameter> investmentTypeParameterJoin = root.join(
        "investmentTypeParameter", JoinType.LEFT);

    Predicate isNotFollowOn = criteriaBuilder.notEqual(
        investmentTypeParameterJoin.get("investmentType"), DealTypeEnum.FOLLOWONINV);
    criteria.add(isNotFollowOn);

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(currentUser,
        accessRightsDefaultService.getPermissionType(
            AccessRightsModuleEnum.PIPELINE, PrivilegeLevelsConstants.LIST_ACCESS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(currentUser.getId(), PrivilegeLevelsConstants.LIST_ACCESS,
            AccessRightsModuleEnum.PIPELINE));
    Predicate accessRights = accessRightsDealSpecification.toCustomPredicate(root, query, criteriaBuilder);
    if (accessRights != null) {
      predicates.add(accessRights);
    }

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Deal> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<Deal>(count, typedQuery.getResultList());
  }

  public List<Predicate> createWorkflowPredicate(Long workflowDefinitionId, StatusDto status, Byte isCombineDealsMode, Byte isSynonymsMode,
      Root<Deal> root,
      CriteriaBuilder criteriaBuilder) {
    List<Predicate> criteria = new ArrayList<>();
    Join<Deal, DynamicLifeCycle> lifeCycle = root.join("dynamicLifeCycle");
    Join<DynamicLifeCycle, WorkflowInstance> workflowInstance = lifeCycle.join("workflowInstance");
    if (isSynonymsMode == 0) {
      Join<WorkflowInstance, Status> dealStatus = workflowInstance.join("currentStatus");
      criteria.add(criteriaBuilder.equal(dealStatus.get("label"), status.getLabel()));
    } else if (isSynonymsMode == 1) {
      Set<String> synonymsList = new HashSet<>();
      extractOriginalStatus(status, synonymsList);
      Set<Long> ids = new HashSet<>();
      ids.add(status.getId());
      extractSynonyms(ids);
      for (Long id : ids) {
        synonymsList.add(statusRepository.findById(id).orElse(null).getLabel());
      }
      Join<WorkflowInstance, Status> dealStatus = workflowInstance.join("currentStatus");
      criteria.add(dealStatus.get("label").in(synonymsList));
    }
    if (isCombineDealsMode == 0) {
      Join<DynamicLifeCycle, WorkflowDefinition> workflowDefinition = lifeCycle.join(
          "workflowDefinition");
      criteria.add(criteriaBuilder.equal(workflowDefinition.get("id"), workflowDefinitionId));
    }
    return criteria;
  }

  public Predicate createCanAccessDeal(Root<Deal> root, CriteriaBuilder criteriaBuilder, AIUser currentUser, CriteriaQuery<Deal> query) {
    Path<AIUser> confidential = root.get("confidential");
    Predicate publicDealPredicate = criteriaBuilder.equal(confidential,
        criteriaBuilder.literal(false));
    Predicate privateDealPredicate = criteriaBuilder.equal(confidential,
        criteriaBuilder.literal(true));

    Join<AIUser, Deal> dealOwner = root.join("dealOwners", JoinType.LEFT);
    Predicate dealOwnerPredicate = criteriaBuilder.equal(dealOwner.get("id"), currentUser.getId());

    Predicate canAccessPrivateDealPredicate = createCanAccessPrivateDealPredicate(query, criteriaBuilder, root);

    Predicate emptyConfigPredicate = createEmptyConfigPredicate(query, criteriaBuilder, root);

    Predicate isSuperAdminPredicate = createSuperAdminPredicate(query, criteriaBuilder, currentUser);

    Predicate canAccessPublicDealPredicate = createCanAccessPublicDealPredicate(query, criteriaBuilder, root);
    Predicate canAccessDeal = criteriaBuilder.or(
        criteriaBuilder.and(publicDealPredicate, canAccessPublicDealPredicate),
        criteriaBuilder.and(privateDealPredicate,
            criteriaBuilder.or(isSuperAdminPredicate, dealOwnerPredicate,
                canAccessPrivateDealPredicate,
                emptyConfigPredicate)));
    return canAccessDeal;
  }

  public Predicate createCanAccessPrivateDealPredicate(CriteriaQuery<Deal> query, CriteriaBuilder criteriaBuilder, Root<Deal> root) {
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
        dealConfigurationRoot, sessionBean.getUser());
    subqueryDealConfig.where(
        criteriaBuilder.and(dealConfigIsViewPredicate, criteriaBuilder.exists(userSubQuery),
            criteriaBuilder.equal(configDeal.get("id"), root.get("id"))));
    return criteriaBuilder.exists(subqueryDealConfig);
  }

  public Predicate createEmptyConfigPredicate(CriteriaQuery<Deal> query, CriteriaBuilder criteriaBuilder, Root<Deal> root) {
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
        emptyConfigurationRoot, sessionBean.getUser());
    emptySubqueryConfig.where(criteriaBuilder.and(criteriaBuilder.exists(emptyUserSubQuery),
        emptyConfigIsViewPredicate, criteriaBuilder.equal(emptyConfigDeal.get("id"), root.get("id"))));

    return criteriaBuilder.exists(emptySubqueryConfig);
  }

  public Predicate createCanAccessPublicDealPredicate(CriteriaQuery<Deal> query, CriteriaBuilder criteriaBuilder, Root<Deal> root) {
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

    return criteriaBuilder.exists(publicSubQuery);
  }

  public Predicate createSuperAdminPredicate(CriteriaQuery<Deal> query, CriteriaBuilder criteriaBuilder, AIUser currentUser) {
    Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
    Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
    superAdminSubQuery.select(superAdmin.get("id"));
    Predicate idPredicate = criteriaBuilder.equal(superAdmin.get("id"), currentUser.getId());
    Predicate superAdminPredicate = criteriaBuilder.equal(superAdmin.get("superAdmin"),
        criteriaBuilder.literal(true));
    superAdminSubQuery.where(criteriaBuilder.and(idPredicate, superAdminPredicate));
    return criteriaBuilder.exists(superAdminSubQuery);
  }


  private void extractSynonyms(Set<Long> ids) {
    int previous_size = ids.size();
    List<Status> statusList = statusRepository.extractSynonyms(ids);
    for (Status aStatus : statusList) {
      ids.add(aStatus.getId());
    }
    if (previous_size < ids.size()) {
      extractSynonyms(ids);
    }
  }

  private void extractOriginalStatus(StatusDto status, Set<String> synonymsList) {
    synonymsList.add(status.getLabel());
    if (status.getOriginalStatus() != null) {
      extractOriginalStatus(status.getOriginalStatus(), synonymsList);
    }
  }

  @Override
  public ResultListWrapper<Deal> findDealPortfolioCustom(List<Long> sectors, List<Long> funds,
      List<Office> offices,
      List<Long> locations, Date startInvestDate, Date endInvestDate, Date startExitDate,
      Date endExitDate,
      List<Long> africinvestSectors, Pageable pageable, boolean isPageable) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Deal> query = criteriaBuilder.createQuery(Deal.class);
    query.distinct(true);
    Root<Deal> root = query.from(Deal.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    criteria.add(criteriaBuilder.equal(root.get("disabled"), criteriaBuilder.literal(false)));
    Join<Deal, InvestmentTypeParameter> investmentTypeParameterJoin = root.join(
        "investmentTypeParameter", JoinType.LEFT);
    Join<Deal, Parameter> parameterJoin = investmentTypeParameterJoin.join("investmentType",
        JoinType.LEFT);

    criteria.add(criteriaBuilder.notEqual(parameterJoin.get("value"), "Follow-on Investment"));

    criteria.add(createDealStatusPredicate(root));

    if (!africinvestSectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Parameter> sector = companies.join("africinvestSector");
      criteria.add(sector.get("id").in(africinvestSectors));
    }
    if (!offices.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Office> officeInCharge = companies.join("office");
      criteria.add(officeInCharge.in(offices));
    }
    if (!locations.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Location> country = companies.join("country");
      criteria.add(country.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, GICS> sector = companies.join("sectors");
      criteria.add(sector.get("id").in(sectors));
    }

    if (!funds.isEmpty()) {
      criteria.add(createFundPredicate(funds, root, criteriaBuilder));
    }

    if (startInvestDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(
          criteriaBuilder.greaterThanOrEqualTo(root.<Date>get("investmentDate"), startInvestDate));
    }
    if (endInvestDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(
          criteriaBuilder.lessThanOrEqualTo(root.<Date>get("investmentDate"), endInvestDate));
    }
    if (startExitDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(
          criteriaBuilder.greaterThanOrEqualTo(root.<Date>get("exitValoDate"), startExitDate));
    }
    if (endExitDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.<Date>get("exitValoDate"), endExitDate));
    }

    AIUser currentUser = sessionBean.getUser();

    criteria.add(createCanAccessDeal(root, criteriaBuilder, currentUser, query));

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("investmentDate")));
    TypedQuery<Deal> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<Deal>(count, typedQuery.getResultList());
  }

  private Predicate createFundPredicate(List<Long> funds, Root<Deal> root, CriteriaBuilder criteriaBuilder) {
    Join<Fund, Deal> fstInvestment = root.join("firstInvestment", JoinType.LEFT)
        .join("investmentEntity",
            JoinType.LEFT);
    Join<Fund, Deal> sndInvestment = root.join("coInvestments", JoinType.LEFT)
        .join("investmentEntity",
            JoinType.LEFT);
    return
        criteriaBuilder.or(fstInvestment.get("id").in(funds), sndInvestment.get("id").in(funds));
  }

  private Predicate createDealStatusPredicate(Root<Deal> root) {
    List<String> status = new ArrayList<String>();
    List<Status> statuses = workflowService.getAllPortfolioAndExitedStatus();
    for (Status stat : statuses) {
      status.add(stat.getLabel());
    }

    Join<Deal, DynamicLifeCycle> lifeCycle = root.join("dynamicLifeCycle");
    Join<DynamicLifeCycle, WorkflowInstance> workflowInstance = lifeCycle.join("workflowInstance");
    Join<WorkflowInstance, Status> dealStatus = workflowInstance.join("currentStatus");
    return dealStatus.get("label").in(status);
  }

  @Override
  public ResultListWrapper<Deal> findInvestorDealPortfolioCustom(List<Long> sectors,
      List<Long> funds,
      List<Office> offices, List<Long> locations, Date startInvestDate, Date endInvestDate,
      Date startExitDate,
      Date endExitDate, List<Long> africinvestSectors, Pageable pageable, boolean isPageable) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Deal> query = criteriaBuilder.createQuery(Deal.class);
    query.distinct(true);
    Root<Deal> root = query.from(Deal.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    criteria.add(criteriaBuilder.equal(root.get("disabled"), criteriaBuilder.literal(false)));
    Join<Deal, InvestmentTypeParameter> investmentTypeParameterJoin = root.join(
        "investmentTypeParameter", JoinType.LEFT);

    Predicate isNotFollowOn = criteriaBuilder.notEqual(
        investmentTypeParameterJoin.get("investmentType"), DealTypeEnum.FOLLOWONINV);

    criteria.add(createDealStatusPredicate(root));

    if (!africinvestSectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Parameter> sector = companies.join("africinvestSector");
      criteria.add(sector.get("id").in(africinvestSectors));
    }
    if (!offices.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Office> officeInCharge = companies.join("office");
      criteria.add(officeInCharge.in(offices));
    }
    if (!locations.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, Location> country = companies.join("country");
      criteria.add(country.get("id").in(locations));
    }

    if (!sectors.isEmpty()) {
      Join<Deal, Company> companies = root.join("company");
      Join<Company, GICS> sector = companies.join("sectors");
      criteria.add(sector.get("id").in(sectors));
    }

    if (!funds.isEmpty()) {
      criteria.add(createFundPredicate(funds, root, criteriaBuilder));
    }

    if (startInvestDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(
          criteriaBuilder.greaterThanOrEqualTo(root.<Date>get("investmentDate"), startInvestDate));
    }
    if (endInvestDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(
          criteriaBuilder.lessThanOrEqualTo(root.<Date>get("investmentDate"), endInvestDate));
    }
    if (startExitDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(
          criteriaBuilder.greaterThanOrEqualTo(root.<Date>get("exitValoDate"), startExitDate));
    }
    if (endExitDate != null) {
      Join<Deal, Company> companies = root.join("company");
      criteria.add(criteriaBuilder.lessThanOrEqualTo(root.<Date>get("exitValoDate"), endExitDate));
    }

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("investmentDate")));
    TypedQuery<Deal> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    if (isPageable) {
      typedQuery.setMaxResults(pageable.getPageSize());
      typedQuery.setFirstResult(pageable.getPageNumber() * pageable.getPageSize());
    }
    return new ResultListWrapper<Deal>(count, typedQuery.getResultList());
  }


  @Override
  public ResultListWrapper<Deal> findGlobalSearchDealByName(String word, AIUser currentUser) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    entityManager.getMetamodel();
    CriteriaQuery<Deal> query = criteriaBuilder.createQuery(Deal.class);
    query.distinct(true);
    Root<Deal> root = query.from(Deal.class);
    List<Predicate> criteria = new ArrayList<Predicate>();

    criteria.add(criteriaBuilder.equal(root.get("disabled"), criteriaBuilder.literal(false)));
    Join<Deal, InvestmentTypeParameter> investmentTypeParameterJoin = root.join(
        "investmentTypeParameter", JoinType.LEFT);
    criteria.add(criteriaBuilder.notEqual(investmentTypeParameterJoin.get("investmentType"),
        DealTypeEnum.FOLLOWONINV));

    if (word != null) {
      Expression companyName = root.get("company").get("name");
      Expression fundName = criteriaBuilder.concat("_",
          root.join("firstInvestment", JoinType.LEFT).join("investmentEntity", JoinType.LEFT).get("shortName"));
      Expression fullname = criteriaBuilder.concat(companyName, fundName);
      Predicate namePredicate = criteriaBuilder.or(
          criteriaBuilder.like(companyName, "%" + word + "%"),
          criteriaBuilder.like(fullname, "%" + word + "%"));
      criteria.add(namePredicate);

    }

    criteria.add(createCanAccessDeal(root, criteriaBuilder, currentUser, query));

    Predicate filter = criteriaBuilder.and(criteria.toArray(new Predicate[criteria.size()]));
    List<Predicate> predicates = new ArrayList<Predicate>();
    predicates.add(filter);

    query.where(predicates.toArray(new Predicate[0]));
    query.orderBy(criteriaBuilder.desc(root.get("creationDate")));
    TypedQuery<Deal> typedQuery = entityManager.createQuery(query);
    Long count = Long.valueOf(typedQuery.getResultList().size());
    return new ResultListWrapper<Deal>(count, typedQuery.getResultList());
  }


}
