package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class BankAccountSpecification implements FilterSpecification<BankAccount> {

  List<Long> investorIds;

  @Override
  public Predicate toFilterPredicate(Root<BankAccount> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (investorIds != null && !investorIds.isEmpty()) {
      predicateList.add(root.get("investor").get("id").in(investorIds));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));

  }
}
