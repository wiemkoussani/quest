package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.investor.Investor;
import java.util.Set;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsInvestorSpecification implements Specification<Investor> {

  private Set<Long> permittedOwnerIds;

  private Set<Long> entityIds;

  @Override
  public Predicate toPredicate(Root<Investor> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  public Predicate toCustomPredicate(Root<Investor> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Predicate accessRights = null;
    if (permittedOwnerIds != null) {
      Expression<Long> contactOwnerIdExpression = root.join("investorOwners", JoinType.LEFT)
          .get("id");
      accessRights = contactOwnerIdExpression.in(permittedOwnerIds);
      if (entityIds != null) {
        accessRights = builder.or(accessRights, root.get("id").in(entityIds));
      }
      return accessRights;
    }
    return builder.and();
  }
}
