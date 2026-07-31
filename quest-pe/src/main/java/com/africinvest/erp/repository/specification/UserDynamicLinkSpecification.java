package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class UserDynamicLinkSpecification implements FilterSpecification<UserDynamicLink> {

  private Long userId;

  private List<AfricinvestEntityEnumType> entityTypes;

  private List<String> relationTypes;

  private List<String> entityNames;


  @Override
  public Predicate toFilterPredicate(Root<UserDynamicLink> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (userId != null) {
      predicateList.add(builder.equal(root.get("user").get("id"), userId));
    }

    if (entityTypes != null && !entityTypes.isEmpty()) {
      predicateList.add(root.get("entityType").in(entityTypes));
    }

    if (relationTypes != null && !relationTypes.isEmpty()) {
      predicateList.add(root.get("subType").in(relationTypes));
    }

    if (entityNames != null && !entityNames.isEmpty()) {
      predicateList.add(root.get("entityName").in(entityNames));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
