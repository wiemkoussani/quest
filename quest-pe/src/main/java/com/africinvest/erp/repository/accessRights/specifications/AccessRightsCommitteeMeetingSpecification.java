package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.accessRights.DefaultPermissionType;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
import java.util.Set;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsCommitteeMeetingSpecification implements Specification<CommitteeMeeting> {

  private AIUser currentUser;
  private List<DefaultPermissionType> committeePermissionTypes;
  private Set<Long> entityIds;

  @Override
  public Predicate toPredicate(Root<CommitteeMeeting> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    return toCustomPredicate(root, query, builder);
  }

  public Predicate toCustomPredicate(Root<CommitteeMeeting> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    if (committeePermissionTypes != null) {
      if (committeePermissionTypes.contains(DefaultPermissionType.PUBLIC)) {
        return builder.and();
      }
      if (committeePermissionTypes.isEmpty()) {
        Predicate permittedEntityIds = root.get("id").in(entityIds);
        return permittedEntityIds;
      }
      if (committeePermissionTypes.contains(DefaultPermissionType.OWNER)) {
        Expression<Long> ownerIdExpression = root.join("signatures", JoinType.LEFT).get("permanentMember").get("id");
        Predicate accessRights = ownerIdExpression.in(currentUser.getId());
        if (committeePermissionTypes.contains(DefaultPermissionType.FUND_TEAM)) {

          Predicate teammateAccessRights = root.join("presenceForms", JoinType.LEFT).get("nonPermanentMember").get("id")
              .in(currentUser.getId());
          accessRights = builder.or(accessRights, teammateAccessRights);
        }
        accessRights = builder.or(accessRights, root.get("id").in(entityIds));
        return accessRights;
      }
    }
    return builder.and();

  }
}
