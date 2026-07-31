package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class ComplianceRuleSpecification implements FilterSpecification<ComplianceRule> {

  private boolean includeSubRule;

  @Override
  public Predicate toFilterPredicate(Root<ComplianceRule> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (!includeSubRule) {
      predicateList.add(builder.equal(root.get("isSubRule"), false));
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
