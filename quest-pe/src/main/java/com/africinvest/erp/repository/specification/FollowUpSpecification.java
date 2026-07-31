package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class FollowUpSpecification implements FilterSpecification<FollowUp> {

  Long relatedToId;
  Long activityId;

  @Override
  public Predicate toFilterPredicate(Root<FollowUp> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    Predicate predicate = builder.and();
    if (activityId != null) {
      predicate = builder.and(predicate, builder.equal(root.join("activity", JoinType.LEFT).get("id"), activityId));
    }
    if (relatedToId != null) {
      predicate = builder.and(predicate, builder.equal(root.join("relatedTo", JoinType.LEFT).get("id"), relatedToId));
    }
    return predicate;
  }
}
