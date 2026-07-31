package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.accessRights.DefaultPermissionType;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import java.util.Set;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsDealSpecification implements Specification<Deal> {

  private AIUser currentUser;
  private List<DefaultPermissionType> defaultPermissionType;
  private Set<Long> entityIds;

  @Override
  public Predicate toPredicate(Root<Deal> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  public Predicate toCustomPredicate(Root<Deal> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    if (defaultPermissionType != null) {
      if (defaultPermissionType.contains(DefaultPermissionType.PUBLIC)) {
        return builder.and();
      }

      if (defaultPermissionType.isEmpty()) {
        Predicate permittedEntityIds = root.get("id").in(entityIds);
        return permittedEntityIds;
      }

      if (defaultPermissionType.contains(DefaultPermissionType.OWNER)) {
        Expression<Long> dealOwnerIdExpression = root.join("dealOwners", JoinType.LEFT).get("id");
        Predicate accessRights = builder.equal(dealOwnerIdExpression, (currentUser.getId()));

        if (defaultPermissionType.contains(DefaultPermissionType.FUND_TEAM)) {
          Join joinFirstInvestmentTeamMembers = root.join("firstInvestment", JoinType.LEFT)
              .join("investmentEntity", JoinType.LEFT).join("dynamicTeam", JoinType.LEFT).join("teamMembers", JoinType.LEFT);

          Predicate firstInvestementPredicate = builder.and(
              builder.equal(joinFirstInvestmentTeamMembers.get("concreteUser").get("id"), currentUser.getId()),
              builder.equal(joinFirstInvestmentTeamMembers.get("active"), true));

          Join<?, ?> joinSecondInvestmentTeamMembers = root.join("coInvestments", JoinType.LEFT)
              .join("investmentEntity", JoinType.LEFT).join("dynamicTeam", JoinType.LEFT).join("teamMembers", JoinType.LEFT);

          Predicate secondInvestementPredicate = builder.and(
              builder.equal(joinSecondInvestmentTeamMembers.get("concreteUser").get("id"), currentUser.getId()),
              builder.equal(joinSecondInvestmentTeamMembers.get("active"), true));

          accessRights = builder.or(accessRights,
              firstInvestementPredicate,
              secondInvestementPredicate);
        }

        if (defaultPermissionType.contains(DefaultPermissionType.DEAL_TEAM)) {
          Expression<Long> teammateIdExpression = root.join("dynamicDealTeam", JoinType.LEFT).join("teamMembers", JoinType.LEFT)
              .get("concreteUser").get("id");
          accessRights = builder.or(accessRights, builder.equal(teammateIdExpression, currentUser.getId()));
        }
        accessRights = builder.or(accessRights, root.get("id").in(entityIds));
        return accessRights;
      }

    }
    return builder.and();
  }
}
