package com.africinvest.utils;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import jakarta.persistence.criteria.*;

public class GeneralSpecificationUtils {

  public static Subquery<Long> generateAuthorizedUsersSubQuery(AbstractQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot, AIUser currentUser) {

    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Join<Role, RoleBasedAccessConfiguration> configurationRole = configurationRoot.join("roles");
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    // positions predicate
    Predicate positionPredicate = createPermittedPositionPredicate(query, builder, currentUser, configurationRole);

    // offices predicate
    Predicate officePredicate = createPermittedOfficePredicate(query, builder, currentUser, configurationRole);

    // roles predicate
    Predicate rolePredicate = createPermittedRolePredicate(query, builder, currentUser, configurationRole);

    // fund Team predicate
    Predicate FTPredicate = createPermittedFundTeamPredicate(query, builder, configurationRole, userRoot);

    // deal Team predicate
    Predicate DTPredicate = getPermittedDealTeamPredicate(query, builder, configurationRole, userRoot);

    // Subqueries to check if role restrictions exist
    Subquery<Long> rolePositionExistsSubquery = query.subquery(Long.class);
    Root<Role> rolePosExistsRoot = rolePositionExistsSubquery.from(Role.class);
    rolePositionExistsSubquery.select(rolePosExistsRoot.join("positions").get("id"));
    rolePositionExistsSubquery.where(builder.equal(rolePosExistsRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> roleOfficeExistsSubquery = query.subquery(Long.class);
    Root<Role> roleOffExistsRoot = roleOfficeExistsSubquery.from(Role.class);
    roleOfficeExistsSubquery.select(roleOffExistsRoot.join("offices").get("id"));
    roleOfficeExistsSubquery.where(builder.equal(roleOffExistsRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> roleExistsSubquery = query.subquery(Long.class);
    Root<Role> roleExistsRoot = roleExistsSubquery.from(Role.class);
    roleExistsSubquery.select(roleExistsRoot.join("roles").get("id"));
    roleExistsSubquery.where(builder.equal(roleExistsRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> roleFundExistsSubquery = query.subquery(Long.class);
    Root<Role> roleFundExistsRoot = roleFundExistsSubquery.from(Role.class);
    roleFundExistsSubquery.select(roleFundExistsRoot.join("funds").get("id"));
    roleFundExistsSubquery.where(builder.equal(roleFundExistsRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> roleDealExistsSubquery = query.subquery(Long.class);
    Root<Role> roleDealExistsRoot = roleDealExistsSubquery.from(Role.class);
    roleDealExistsSubquery.select(roleDealExistsRoot.join("deals").get("id"));
    roleDealExistsSubquery.where(builder.equal(roleDealExistsRoot.get("id"), configurationRole.get("id")));

    // Blacklist subquery - select user IDs from blacklist
    Subquery<Long> blackSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> blackConfigRoot = blackSubQuery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> blackListJoin = blackConfigRoot.join("blackListUsers");
    blackSubQuery.select(blackListJoin.get("id"));
    blackSubQuery.where(builder.equal(configurationRoot.get("id"), blackConfigRoot.get("id")));

    // Whitelist subquery - select user IDs from whitelist
    Subquery<Long> whiteSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> whiteConfigRoot = whiteSubQuery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> whiteListJoin = whiteConfigRoot.join("whiteListUsers");
    whiteSubQuery.select(whiteListJoin.get("id"));
    whiteSubQuery.where(builder.equal(configurationRoot.get("id"), whiteConfigRoot.get("id")));

    // Current user ID expression
    Expression<Long> currentUserIdExpr = builder.literal(currentUser.getId());

    // Blacklist predicate - user not in blacklist
    Predicate blackListPredicate = builder.or(
        builder.not(builder.exists(blackSubQuery)),
        builder.and(builder.exists(blackSubQuery),
            builder.not(currentUserIdExpr.in(blackSubQuery))));

    // Whitelist predicate - user in whitelist
    Predicate whiteListPredicate = builder.and(
        builder.exists(whiteSubQuery),
        currentUserIdExpr.in(whiteSubQuery));

    // Check if any role restriction exists
    Predicate notEmptyRolePredicate = builder.or(
        builder.exists(rolePositionExistsSubquery),
        builder.exists(roleOfficeExistsSubquery),
        builder.exists(roleExistsSubquery),
        builder.exists(roleFundExistsSubquery),
        builder.exists(roleDealExistsSubquery));

    userSubQuery.where(
        builder.and(blackListPredicate,
            builder.and(idPredicate,
                builder.or(
                    builder.and(notEmptyRolePredicate, positionPredicate, officePredicate,
                        rolePredicate, FTPredicate, DTPredicate),
                    whiteListPredicate))));

    return userSubQuery;
  }

  private static Predicate getPermittedDealTeamPredicate(AbstractQuery<?> query, CriteriaBuilder builder,
      Join<Role, RoleBasedAccessConfiguration> configurationRole, Root<AIUser> userRoot) {

    Subquery<Long> roleDealTeamSubquery = query.subquery(Long.class);
    Root<Role> roleDealTeamRoot = roleDealTeamSubquery.from(Role.class);
    Join<Role, ?> roleDeals = roleDealTeamRoot.join("deals");
    roleDealTeamSubquery.select(roleDeals.get("id"));
    roleDealTeamSubquery.where(builder.equal(roleDealTeamRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> subqueryDeal = query.subquery(Long.class);
    Root<Deal> dealRoot = subqueryDeal.from(Deal.class);
    Join<Deal, ?> dealTeam = dealRoot.join("dynamicDealTeam");
    Join<?, ?> memberDTInstances = dealTeam.join("teamMembers", JoinType.LEFT);
    Join<?, ?> concreteDTUser = memberDTInstances.join("concreteUser", JoinType.LEFT);
    subqueryDeal.select(concreteDTUser.get("id"));
    subqueryDeal.where(dealRoot.get("id").in(roleDealTeamSubquery));

    return builder.or(
        builder.not(builder.exists(roleDealTeamSubquery)),
        builder.and(builder.exists(roleDealTeamSubquery),
            userRoot.get("id").in(subqueryDeal)));
  }

  private static Predicate createPermittedFundTeamPredicate(AbstractQuery<?> query, CriteriaBuilder builder,
      Join<Role, RoleBasedAccessConfiguration> configurationRole, Root<AIUser> userRoot) {

    Subquery<Long> roleFundTeamSubquery = query.subquery(Long.class);
    Root<Role> roleFundTeamRoot = roleFundTeamSubquery.from(Role.class);
    Join<Role, ?> roleFunds = roleFundTeamRoot.join("funds");
    roleFundTeamSubquery.select(roleFunds.get("id"));
    roleFundTeamSubquery.where(builder.equal(roleFundTeamRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> subqueryFund = query.subquery(Long.class);
    Root<Fund> fundRoot = subqueryFund.from(Fund.class);
    Join<Fund, ?> fundTeam = fundRoot.join("dynamicTeam");
    Join<?, ?> memberInstances = fundTeam.join("teamMembers", JoinType.LEFT);
    Join<?, ?> concreteUser = memberInstances.join("concreteUser", JoinType.LEFT);
    subqueryFund.select(concreteUser.get("id"));
    subqueryFund.where(fundRoot.get("id").in(roleFundTeamSubquery));

    return builder.or(
        builder.not(builder.exists(roleFundTeamSubquery)),
        builder.and(builder.exists(roleFundTeamSubquery),
            userRoot.get("id").in(subqueryFund)));
  }

  private static Predicate createPermittedRolePredicate(AbstractQuery<?> query, CriteriaBuilder builder, AIUser currentUser,
      Join<Role, RoleBasedAccessConfiguration> configurationRole) {

    Subquery<Long> roleSubquery = query.subquery(Long.class);
    Root<Role> roleRoot = roleSubquery.from(Role.class);
    Join<Role, ?> rolesJoin = roleRoot.join("roles");
    roleSubquery.select(rolesJoin.get("id"));
    roleSubquery.where(builder.equal(roleRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> userRoleSubquery = query.subquery(Long.class);
    Root<AIUser> userRoleRoot = userRoleSubquery.from(AIUser.class);
    Join<AIUser, ?> userRolesJoin = userRoleRoot.join("roles");
    userRoleSubquery.select(userRolesJoin.get("id"));
    userRoleSubquery.where(builder.equal(userRoleRoot.get("id"), currentUser.getId()));

    Subquery<Long> userRoleIdSubquery = query.subquery(Long.class);
    Root<AIUser> userRoleIdRoot = userRoleIdSubquery.from(AIUser.class);
    Join<AIUser, ?> userRoleIdJoin = userRoleIdRoot.join("roles");
    userRoleIdSubquery.select(userRoleIdJoin.get("id"));
    userRoleIdSubquery.where(
        builder.and(
            builder.equal(userRoleIdRoot.get("id"), currentUser.getId()),
            userRoleIdJoin.get("id").in(roleSubquery)
        )
    );

    return builder.or(
        builder.and(builder.exists(userRoleSubquery), builder.not(builder.exists(roleSubquery))),
        builder.and(builder.not(builder.exists(userRoleSubquery)), builder.not(builder.exists(roleSubquery))),
        builder.and(builder.exists(userRoleSubquery), builder.exists(roleSubquery), builder.exists(userRoleIdSubquery)));
  }

  private static Predicate createPermittedPositionPredicate(AbstractQuery<?> query, CriteriaBuilder builder, AIUser currentUser,
      Join<Role, RoleBasedAccessConfiguration> configurationRole) {

    Subquery<Long> rolePositionSubquery = query.subquery(Long.class);
    Root<Role> rolePosRoot = rolePositionSubquery.from(Role.class);
    Join<Role, ?> rolePositionsJoin = rolePosRoot.join("positions");
    rolePositionSubquery.select(rolePositionsJoin.get("id"));
    rolePositionSubquery.where(builder.equal(rolePosRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> userPositionSubquery = query.subquery(Long.class);
    Root<AIUser> userPosRoot = userPositionSubquery.from(AIUser.class);
    userPositionSubquery.select(userPosRoot.get("position").get("id"));
    userPositionSubquery.where(builder.equal(userPosRoot.get("id"), currentUser.getId()));

    return builder.or(
        builder.and(builder.exists(userPositionSubquery),
            builder.not(builder.exists(rolePositionSubquery))),
        builder.and(builder.not(builder.exists(userPositionSubquery)),
            builder.not(builder.exists(rolePositionSubquery))),
        builder.and(builder.exists(userPositionSubquery), builder.exists(rolePositionSubquery),
            userPositionSubquery.in(rolePositionSubquery)));
  }

  private static Predicate createPermittedOfficePredicate(AbstractQuery<?> query, CriteriaBuilder builder, AIUser currentUser,
      Join<Role, RoleBasedAccessConfiguration> configurationRole) {

    Subquery<Long> roleOfficeSubquery = query.subquery(Long.class);
    Root<Role> roleOffRoot = roleOfficeSubquery.from(Role.class);
    Join<Role, ?> roleOfficesJoin = roleOffRoot.join("offices");
    roleOfficeSubquery.select(roleOfficesJoin.get("id"));
    roleOfficeSubquery.where(builder.equal(roleOffRoot.get("id"), configurationRole.get("id")));

    Subquery<Long> userOfficeSubquery = query.subquery(Long.class);
    Root<AIUser> userOfficeRoot = userOfficeSubquery.from(AIUser.class);
    userOfficeSubquery.select(userOfficeRoot.get("office").get("id"));
    userOfficeSubquery.where(builder.equal(userOfficeRoot.get("id"), currentUser.getId()));

    return builder.or(
        builder.and(builder.exists(userOfficeSubquery),
            builder.not(builder.exists(roleOfficeSubquery))),
        builder.and(builder.not(builder.exists(userOfficeSubquery)),
            builder.not(builder.exists(roleOfficeSubquery))),
        builder.and(builder.exists(userOfficeSubquery), builder.exists(roleOfficeSubquery),
            userOfficeSubquery.in(roleOfficeSubquery)));
  }

  public static Subquery<Long> generateEmptyRolesAuthorizedUsersSubQuery(
      AbstractQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot,
      AIUser currentUser) {

    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    Subquery<Long> whiteSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> whiteConfigRoot = whiteSubQuery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> whiteListJoin = whiteConfigRoot.join("whiteListUsers");
    whiteSubQuery.select(whiteListJoin.get("id"));
    whiteSubQuery.where(builder.equal(configurationRoot.get("id"), whiteConfigRoot.get("id")));

    Expression<Long> currentUserIdExpr = builder.literal(currentUser.getId());

    Predicate whiteListPredicate = builder.and(
        builder.exists(whiteSubQuery),
        currentUserIdExpr.in(whiteSubQuery));

    Subquery<Long> roleConfSubquery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfRoot = roleConfSubquery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, Role> rolesJoin = roleConfRoot.join("roles");
    roleConfSubquery.select(rolesJoin.get("id"));
    roleConfSubquery.where(builder.equal(roleConfRoot.get("id"), configurationRoot.get("id")));

    Predicate notEmptyConfigRolesPredicate = builder.exists(roleConfSubquery);

    userSubQuery.where(
        builder.and(idPredicate, builder.not(notEmptyConfigRolesPredicate), whiteListPredicate));

    return userSubQuery;
  }

  public static Subquery<Long> generateEmptyRolesAuthorizedUsersSubQueryWithBlackList(CriteriaQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot,
      AIUser currentUser) {
    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    // Blacklist subquery - select user IDs
    Subquery<Long> blacklistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> blackConfigRoot = blacklistSubQuery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> blackListJoin = blackConfigRoot.join("blackListUsers");
    blacklistSubQuery.select(blackListJoin.get("id"));
    Predicate blackPredicate = builder.equal(configurationRoot.get("id"), blackConfigRoot.get("id"));
    blacklistSubQuery.where(blackPredicate);

    // Whitelist subquery - select user IDs
    Subquery<Long> whitelistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> whiteConfigRoot = whitelistSubQuery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> whiteListJoin = whiteConfigRoot.join("whiteListUsers");
    whitelistSubQuery.select(whiteListJoin.get("id"));
    Predicate whitePredicate = builder.equal(configurationRoot.get("id"), whiteConfigRoot.get("id"));
    whitelistSubQuery.where(whitePredicate);

    Expression<Long> currentUserIdExpr = builder.literal(currentUser.getId());

    // Blacklist predicate - user not in blacklist
    Predicate blackListPredicate = builder.or(
        builder.not(builder.exists(blacklistSubQuery)),
        builder.and(builder.exists(blacklistSubQuery),
            builder.not(currentUserIdExpr.in(blacklistSubQuery)))
    );

    // Whitelist predicate - user in whitelist
    Predicate whiteListPredicate = builder.and(
        builder.exists(whitelistSubQuery),
        currentUserIdExpr.in(whitelistSubQuery));

    // Role configuration subquery
    Subquery<Long> roleConfSubquery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfRoot = roleConfSubquery.from(RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, Role> rolesJoin = roleConfRoot.join("roles");
    roleConfSubquery.select(rolesJoin.get("id"));
    Predicate roleConfPredicate = builder.equal(roleConfRoot.get("id"), configurationRoot.get("id"));
    roleConfSubquery.where(roleConfPredicate);

    Predicate notEmptyConfigRolesPredicate = builder.exists(roleConfSubquery);

    userSubQuery.where(
        builder.and(idPredicate, builder.not(notEmptyConfigRolesPredicate), whiteListPredicate,
            blackListPredicate));
    return userSubQuery;
  }

}
