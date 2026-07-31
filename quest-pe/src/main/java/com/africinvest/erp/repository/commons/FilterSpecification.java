package com.africinvest.erp.repository.commons;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public interface FilterSpecification<T> {

  Predicate toFilterPredicate(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder builder);
}
