package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class PostSpecification implements FilterSpecification<Post> {

  Long dealId;
  Long entityId;

  @Override
  public Predicate toFilterPredicate(Root<Post> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (dealId != null) {
      Join<Post, Deal> dealJoin = root.join("deal", JoinType.LEFT);
      Predicate predicate = builder.equal(dealJoin.get("id"), dealId);
      predicateList.add(predicate);
    }
    if (entityId != null) {
      Join<Post, Deal> entitySummaryJoin = root.join("entitySummary", JoinType.LEFT);
      Predicate predicate = builder.equal(entitySummaryJoin.get("id"), entityId);
      predicateList.add(predicate);
    }

    return builder.and(predicateList.toArray(new Predicate[predicateList.size()]));
  }
}
