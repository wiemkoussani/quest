package com.africinvest.erp.repository.deal;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.criteria.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class DealVisibilityRepositoryImpl implements DealVisibilityRepository {

  @Autowired
  private SessionBean sessionBean;

  @Override
  public Subquery<Long> generatePublicDealSubQuery(CriteriaQuery<?> query,
      CriteriaBuilder builder,
      Root<RoleBasedAccessConfiguration> configurationRoot) {
    AIUser currentUser = sessionBean.getUser();
    Subquery<Long> userSubQuery = query.subquery(Long.class);
    Root<AIUser> userRoot = userSubQuery.from(AIUser.class);
    userSubQuery.select(userRoot.get("id"));
    Predicate idPredicate = builder.equal(userRoot.get("id"), currentUser.getId());

    // Blacklist subquery - select user IDs
    Subquery<Long> blacklistSubQuery = query.subquery(Long.class);
    Root<RoleBasedAccessConfiguration> roleConfigRoot = blacklistSubQuery.from(
        RoleBasedAccessConfiguration.class);
    Join<RoleBasedAccessConfiguration, AIUser> blackListJoin = roleConfigRoot.join("blackListUsers");
    blacklistSubQuery.select(blackListJoin.get("id"));
    Predicate configPredicate = builder.equal(configurationRoot.get("id"), roleConfigRoot.get("id"));
    blacklistSubQuery.where(configPredicate);

    // Check if current user's ID is NOT in the blacklist
    Expression<Long> currentUserIdExpr = builder.literal(currentUser.getId());
    Predicate nonBlacklistedPredicate = builder.or(
        builder.not(builder.exists(blacklistSubQuery)),
        builder.and(builder.exists(blacklistSubQuery),
            builder.not(currentUserIdExpr.in(blacklistSubQuery)))
    );

    userSubQuery.where(builder.and(idPredicate, nonBlacklistedPredicate));
    return userSubQuery;
  }

}
