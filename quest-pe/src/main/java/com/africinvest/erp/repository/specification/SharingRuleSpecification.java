package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SharingRuleSpecification implements FilterSpecification<SharingRule> {

  private AccessRightsModuleEnum ModuleName;

  @Override
  public Predicate toFilterPredicate(Root<SharingRule> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (ModuleName != null) {
      predicateList.add(builder.equal(root.get("module").get("name"), ModuleName));
    }
    return builder.and(predicateList.toArray(new Predicate[predicateList.size()]));
  }
}
