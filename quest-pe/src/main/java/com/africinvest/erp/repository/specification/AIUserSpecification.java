package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AIUserTypeEnum;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class AIUserSpecification implements FilterSpecification<AIUser> {

  public AIUserSpecification() {
  }

  @Override
  public Predicate toFilterPredicate(Root<AIUser> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> filterPredicateList = new ArrayList<Predicate>();
    filterPredicateList.add(builder.equal(root.<AIUserTypeEnum>get("type"), AIUserTypeEnum.USER));
    filterPredicateList.add(builder.equal(root.get("disabled"), builder.literal(false)));
    Predicate filterPredicate = builder.or(filterPredicateList.toArray(new Predicate[0]));
    return filterPredicate;
  }

}
