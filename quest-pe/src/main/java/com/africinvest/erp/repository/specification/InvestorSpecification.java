package com.africinvest.erp.repository.specification;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class InvestorSpecification implements FilterSpecification<Investor> {

  private List<Parameter> categoryList;
  private List<Long> locationList;
  private List<InvestorStatusEnum> statusList;
  private AIUser currentUser;


  public InvestorSpecification(AIUser currentUser, List<Parameter> categoryList,
      List<Long> locationList,
      List<InvestorStatusEnum> statusList) {
    this.categoryList = categoryList;
    this.locationList = locationList;
    this.statusList = statusList;
    this.currentUser = currentUser;
  }

  @Override
  public Predicate toFilterPredicate(Root<Investor> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (!categoryList.isEmpty()) {
      List<Long> categoryIds = categoryList.stream().map(Parameter::getId).toList();
      predicateList.add(root.get("investorCategory").get("id").in(categoryIds));
    }
    if (!locationList.isEmpty()) {
      Join<Investor, Location> country = root.join("countries");
      predicateList.add(country.get("id").in(locationList));
    }
    if (!statusList.isEmpty()) {
      predicateList.add(root.get("status").in(statusList));
    }
    if (currentUser != null) {
      Predicate roleBasedAccessPredicate = createRoleBasedAccessPredicate(root, query, builder);

      predicateList.add(roleBasedAccessPredicate);
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }

  public Predicate createRoleBasedAccessPredicate(Root<Investor> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Join<AIUser, Investor> investorOwner = root.join("investorOwners", JoinType.LEFT);
    Predicate ownerPredicate = builder.equal(investorOwner.get("id"), currentUser.getId());

    Subquery<RoleBasedAccessConfiguration> subqueryConfig = query.subquery(
        RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> configurationRoot = subqueryConfig
        .from(RoleBasedAccessConfiguration.class);
    subqueryConfig.select(configurationRoot.get("id"));

    Predicate configIsViewPredicate = builder.equal(
        configurationRoot.<OperationTypeEnum>get("operation"),
        OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> dynamicConfig = configurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Investor, DynamicRoleBasedAccessConfiguration> investorConfig = dynamicConfig.join(
        "relatedTo");
    Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, builder,
        configurationRoot, currentUser);
    subqueryConfig.where(builder.and(configIsViewPredicate, builder.exists(userSubQuery),
        builder.equal(investorConfig.get("id"), root.get("id"))));

    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = getEmptyConfigSubquery(
        root, query, builder);

    Predicate isSuperAdminPredicate = createIsSuperAdminPredicate(query, builder);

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
    Join<Deal, DynamicRoleBasedAccessConfiguration> publicConfigInvestor = publicDynamicConfig.join(
        "relatedTo");
    Subquery<Long> publicInvestorSubQuery = generatePublicInvestorSubQuery(query, builder, publicConfigRoot);
    publicSubQuery.where(
        builder.and(builder.exists(publicInvestorSubQuery), publicConfigIsViewPredicate,
            builder.equal(publicConfigInvestor.get("id"), root.get("id"))));

    Path<AIUser> confidential = root.get("confidential");
    Predicate publicInvestorPredicate = builder.equal(confidential, builder.literal(false));
    Predicate privateInvestorPredicate = builder.equal(confidential, builder.literal(true));

    Predicate roleBasedAccessPredicate = builder.or(builder.and(publicInvestorPredicate, builder.exists(publicSubQuery)),
        builder.and(privateInvestorPredicate,
            builder.or(isSuperAdminPredicate, ownerPredicate,
                builder.exists(subqueryConfig), builder.exists(emptySubqueryConfig))));
    return roleBasedAccessPredicate;
  }

  public Predicate createIsSuperAdminPredicate(CriteriaQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> superAdminSubQuery = query.subquery(Long.class);
    Root<AIUser> superAdmin = superAdminSubQuery.from(AIUser.class);
    superAdminSubQuery.select(superAdmin.get("id"));
    Predicate idPredicate = builder.equal(superAdmin.get("id"), currentUser.getId());
    Predicate superAdminPredicate = builder.equal(superAdmin.get("superAdmin"),
        builder.literal(true));
    superAdminSubQuery.where(builder.and(idPredicate, superAdminPredicate));
    Predicate isSuperAdminPredicate = builder.exists(superAdminSubQuery);
    return isSuperAdminPredicate;
  }

  private Subquery<RoleBasedAccessConfiguration> getEmptyConfigSubquery(Root<Investor> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    Subquery<RoleBasedAccessConfiguration> emptySubqueryConfig = query
        .subquery(RoleBasedAccessConfiguration.class);
    Root<RoleBasedAccessConfiguration> emptyConfigurationRoot = emptySubqueryConfig
        .from(RoleBasedAccessConfiguration.class);
    emptySubqueryConfig.select(emptyConfigurationRoot.get("id"));

    Predicate emptyConfigIsViewPredicate = builder
        .equal(emptyConfigurationRoot.<OperationTypeEnum>get("operation"),
            OperationTypeEnum.VIEW);
    Join<DynamicRoleBasedAccessConfiguration, RoleBasedAccessConfiguration> emptyDynamicConfig = emptyConfigurationRoot
        .join("relatedConfiguration", JoinType.LEFT);
    Join<Investor, DynamicRoleBasedAccessConfiguration> emptyConfigInvestor = emptyDynamicConfig
        .join("relatedTo");
    Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQuery(query, builder,
        emptyConfigurationRoot, currentUser);
    emptySubqueryConfig.where(
        builder.and(builder.exists(emptyUserSubQuery), emptyConfigIsViewPredicate,
            builder.equal(emptyConfigInvestor.get("id"), root.get("id"))));
    return emptySubqueryConfig;
  }

  private Subquery<Long> generatePublicInvestorSubQuery(CriteriaQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot) {
    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    // Subquery to get blacklisted user IDs
    Subquery<Long> blacklistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfigRoot = blacklistSubQuery.from(RoleBasedAccessConfiguration.class);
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
