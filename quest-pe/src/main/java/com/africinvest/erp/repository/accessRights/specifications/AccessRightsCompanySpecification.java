package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.company.Company;
import java.util.Set;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
@NoArgsConstructor
public class AccessRightsCompanySpecification implements Specification<Company> {

  private Set<Long> permittedOwnerIds;
  private Set<Long> entityIds;

  @Override
  public Predicate toPredicate(Root<Company> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  public Predicate toCustomPredicate(Root<Company> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    if (permittedOwnerIds != null) {
      Expression<Long> companyOwnerIdExpression = root.join("companyOwners", JoinType.LEFT)
          .get("id");
      Predicate accessRights = companyOwnerIdExpression.in(permittedOwnerIds);
      if (entityIds != null) {
        accessRights = builder.or(accessRights, root.get("id").in(entityIds));
      }
      return accessRights;
    }
    return builder.and();
  }
}
