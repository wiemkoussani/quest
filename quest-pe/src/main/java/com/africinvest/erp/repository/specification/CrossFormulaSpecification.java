package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.deliverable.CrossFormula;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

public class CrossFormulaSpecification implements FilterSpecification<CrossFormula> {

  public CrossFormulaSpecification() {
  }

  @Override
  public Predicate toFilterPredicate(Root<CrossFormula> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
