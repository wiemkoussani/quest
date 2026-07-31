package com.africinvest.erp.repository.specification;

import static com.africinvest.utils.GeneralSpecificationUtils.generateAuthorizedUsersSubQuery;
import static com.africinvest.utils.GeneralSpecificationUtils.generateEmptyRolesAuthorizedUsersSubQuery;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.OperationTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;

public class InvestorVehicleSpecification implements FilterSpecification<InvestorVehicle> {

  private List<Parameter> typesList;
  private List<Long> locationList;
  private List<Long> parentInvestorsIds;
  private AIUser currentUser;

  public InvestorVehicleSpecification(AIUser currentUser, List<Parameter> typesList,
      List<Long> locationList,
      List<Long> parentInvestorsIds) {
    this.typesList = typesList;
    this.locationList = locationList;
    this.currentUser = currentUser;
    this.parentInvestorsIds = parentInvestorsIds;
  }

  @Override
  public Predicate toFilterPredicate(Root<InvestorVehicle> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    if (!typesList.isEmpty()) {
      List<Long> typesIds = typesList.stream().map(Parameter::getId).toList();
      predicateList.add(root.get("type").get("id").in(typesIds));
    }
    if (!locationList.isEmpty()) {

      Join<InvestorVehicle, Address> addresses = root.join("addresses");
      Join<Address, Location> country = addresses.join("country");
      predicateList.add(country.get("id").in(locationList));
    }
    if (!parentInvestorsIds.isEmpty()) {
      Join<InvestorVehicle, Investor> investorsJoin = root.join("parentInvestor");
      predicateList.add(investorsJoin.get("id").in(parentInvestorsIds));
    }
    if (currentUser != null) {
      Predicate roleBasedAccessPredicate = createRoleBasedAccessPredicate(root, query, builder);

      predicateList.add(roleBasedAccessPredicate);
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

  public Predicate createRoleBasedAccessPredicate(Root<InvestorVehicle> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Join<InvestorVehicle, Investor> investorsJoin = root.join("parentInvestor");
    Join<AIUser, Investor> investorOwner = investorsJoin.join("investorOwners", JoinType.LEFT);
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
    Join<InvestorVehicle, DynamicRoleBasedAccessConfiguration> investorConfig = dynamicConfig.join(
        "relatedTo");
    Subquery<Long> userSubQuery = generateAuthorizedUsersSubQuery(query, builder,
        configurationRoot, currentUser);
    subqueryConfig.where(builder.and(configIsViewPredicate, builder.exists(userSubQuery),
        builder.equal(investorConfig.get("id"), investorsJoin.get("id"))));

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
    Join<InvestorVehicle, DynamicRoleBasedAccessConfiguration> emptyConfigInvestor = emptyDynamicConfig
        .join("relatedTo");
    Subquery<Long> emptyUserSubQuery = generateEmptyRolesAuthorizedUsersSubQuery(query, builder,
        emptyConfigurationRoot, currentUser);
    emptySubqueryConfig.where(
        builder.and(builder.exists(emptyUserSubQuery), emptyConfigIsViewPredicate,
            builder.equal(emptyConfigInvestor.get("id"), investorsJoin.get("id"))));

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
    Join<Deal, DynamicRoleBasedAccessConfiguration> publicConfigInvestor = publicDynamicConfig.join(
        "relatedTo");
    Subquery<Long> publicInvestorSubQuery = generatePublicInvestorSubQuery(query, builder, publicConfigRoot);
    publicSubQuery.where(
        builder.and(builder.exists(publicInvestorSubQuery), publicConfigIsViewPredicate,
            builder.equal(publicConfigInvestor.get("id"), investorsJoin.get("id"))));

    Path<AIUser> confidential = investorsJoin.get("confidential");
    Predicate publicInvestorPredicate = builder.equal(confidential, builder.literal(false));
    Predicate privateInvestorPredicate = builder.equal(confidential, builder.literal(true));

    Predicate roleBasedAccessPredicate = builder.or(builder.and(publicInvestorPredicate, builder.exists(publicSubQuery)),
        builder.and(privateInvestorPredicate,
            builder.or(builder.exists(superAdminSubQuery), ownerPredicate,
                builder.exists(subqueryConfig), builder.exists(emptySubqueryConfig))));
    return roleBasedAccessPredicate;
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

