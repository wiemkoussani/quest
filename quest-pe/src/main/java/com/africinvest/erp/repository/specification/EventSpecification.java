package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.fund.Event;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class EventSpecification implements FilterSpecification<Event> {

  String displayActivityParam;
  Long fundId;


  @Override
  public Predicate toFilterPredicate(Root<Event> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (fundId != null) {
      Predicate fundPredicate = builder.equal(root.join("funds", JoinType.LEFT).get("id"), fundId);
      predicateList.add(fundPredicate);
    }

    if (displayActivityParam.equals("previous")) {

      predicateList.add(builder.lessThan(root.<Date>get("endDate"), new Date()));
      return builder.and(predicateList.toArray(new Predicate[0]));
    }
    if (displayActivityParam.equals("upComing")) {

      predicateList.add(builder.greaterThan(root.<Date>get("startDate"), new Date()));
      return builder.and(predicateList.toArray(new Predicate[0]));
    } else {
      return builder.and(predicateList.toArray(new Predicate[0]));
    }

  }
}
