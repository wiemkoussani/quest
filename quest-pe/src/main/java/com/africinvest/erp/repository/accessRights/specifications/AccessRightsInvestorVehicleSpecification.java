package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.investor.InvestorVehicle;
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

@AllArgsConstructor
@NoArgsConstructor
public class AccessRightsInvestorVehicleSpecification implements Specification<InvestorVehicle> {

  private Set<Long> permittedOwnerIds;

  private Set<Long> entityIds;

  @Override
  public Predicate toPredicate(Root<InvestorVehicle> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  public Predicate toCustomPredicate(Root<InvestorVehicle> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Predicate accessRights = null;
    if (permittedOwnerIds != null) {
      Expression<Long> vehicleOwnerIdExpression = root.join("owners", JoinType.LEFT)
          .get("id");
      accessRights = vehicleOwnerIdExpression.in(permittedOwnerIds);
      if (entityIds != null) {
        accessRights = builder.or(accessRights, root.get("id").in(entityIds));
      }
      return accessRights;
    }
    return builder.and();
  }
}
