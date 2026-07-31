package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.crm.Contact;
import java.util.Set;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor
@AllArgsConstructor
public class AccessRightsContactSpecification implements Specification<Contact> {

  @Override
  public Predicate toPredicate(Root<Contact> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  private Set<Long> permittedOwnerIds;

  private Set<Long> entityIds;

  public Predicate toCustomPredicate(Root<Contact> root, AbstractQuery<?> query, CriteriaBuilder criteriaBuilder) {
    if (permittedOwnerIds != null) {
      Expression<Long> contactOwnerIdExpression = root.join("contactOwner", JoinType.LEFT)
          .get("id");
      Predicate accessRights = contactOwnerIdExpression.in(permittedOwnerIds);
      if (entityIds != null) {
        accessRights = criteriaBuilder.or(accessRights, root.get("id").in(entityIds));
      }
      return accessRights;
    }
    return criteriaBuilder.and();
  }
}
