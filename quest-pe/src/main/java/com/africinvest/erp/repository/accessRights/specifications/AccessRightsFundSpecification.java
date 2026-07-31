package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.accessRights.DefaultPermissionType;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import java.util.Set;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsFundSpecification implements Specification<Fund> {

  private AIUser currentUser;
  private List<DefaultPermissionType> defaultPermissionType;
  private Set<Long> entityIds;

  @Override
  public Predicate toPredicate(Root<Fund> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  public Predicate toCustomPredicate(Root<Fund> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    if (defaultPermissionType != null) {
      if (defaultPermissionType.contains(DefaultPermissionType.PUBLIC)) {
        return builder.and();
      }

      if (defaultPermissionType.isEmpty()) {
        Predicate permittedEntityIds = root.get("id").in(entityIds);
        return permittedEntityIds;
      }

      if (defaultPermissionType.contains(DefaultPermissionType.OWNER)) {
        Expression<Long> fundOwnerIdExpression = root.join("fundOwners", JoinType.LEFT).get("id");
        Predicate accessRights = builder.equal(fundOwnerIdExpression, (currentUser.getId()));

        if (defaultPermissionType.contains(DefaultPermissionType.FUND_TEAM)) {
          Join joinTeamMembers = root.join("dynamicTeam", JoinType.LEFT).join("teamMembers", JoinType.LEFT);
          Predicate teamPredicate = builder.and(builder.equal(joinTeamMembers.get("active"), true),
              builder.equal(joinTeamMembers.get("concreteUser").get("id"), currentUser.getId()));
          accessRights = builder.or(accessRights, teamPredicate);
        }
        accessRights = builder.or(accessRights, root.get("id").in(entityIds));
        return accessRights;
      }

    }
    return builder.and();


  }

}
