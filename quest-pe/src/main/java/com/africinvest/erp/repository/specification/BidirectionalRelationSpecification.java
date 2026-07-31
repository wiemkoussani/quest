package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.relations.BidirectionalRelation;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.*;

public class BidirectionalRelationSpecification
    implements FilterSpecification<BidirectionalRelation> {
  private Long contactId;
  private DynamicRelationDto filter;

  public BidirectionalRelationSpecification(Long contactId, DynamicRelationDto filter) {
    this.contactId = contactId;
    this.filter = filter;
  }

  @Override
  public Predicate toFilterPredicate(
      Root<BidirectionalRelation> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<>();
    Predicate[] predicates = new Predicate[0];

    Join<BidirectionalRelation, AfricinvestEntitySummary> entitySummaryJoin =
        root.join("relationOwner");
    predicateList.add(builder.equal(entitySummaryJoin.get("id"), contactId));

    if (filter != null && (filter.getEntityName() != null)) {
      Join<DynamicLink, AfricinvestEntitySummary> relationOwnerJoin = root.join("opposite");

      Join<BidirectionalRelation, Join<DynamicLink, AfricinvestEntitySummary>> secondJoin =
          relationOwnerJoin.join("relationOwner");

      predicateList.add(builder.like(secondJoin.get("name"), "%" + filter.getEntityName() + "%"));
    }
    if (filter != null && filter.getEntityType() != null) {
      Join<BidirectionalRelation, AfricinvestEntitySummary> relationOwnerJoin =
          root.join("opposite");

      Join<BidirectionalRelation, Join<DynamicLink, AfricinvestEntitySummary>> secondJoin =
          relationOwnerJoin.join("relationOwner");

      predicateList.add(builder.equal(secondJoin.get("type"), filter.getEntityType()));
    }
    if (filter != null && filter.getEntityTypes() != null && !filter.getEntityTypes().isEmpty()) {
      Join<BidirectionalRelation, AfricinvestEntitySummary> relationOwnerJoin =
          root.join("opposite");
      Join<BidirectionalRelation, Join<DynamicLink, AfricinvestEntitySummary>> secondJoin =
          relationOwnerJoin.join("relationOwner");

      CriteriaBuilder.In<AfricinvestEntityEnumType> inClause = builder.in(secondJoin.get("type"));
      for (String entityType : filter.getEntityTypes()) {
        inClause.value(AfricinvestEntityEnumType.valueOf(entityType));
      }
      predicateList.add(inClause);
    }
    if (filter != null
        && filter.getRelationTypes() != null
        && !filter.getRelationTypes().isEmpty()) {
      Join<BidirectionalRelation, AfricinvestEntitySummary> relationOwnerJoin =
          root.join("opposite");

      Join<BidirectionalRelation, Join<DynamicLink, AfricinvestEntitySummary>> secondJoin =
          relationOwnerJoin.join("relationType");

      CriteriaBuilder.In<String> inClause1 = builder.in(secondJoin.get("originalLink"));
      for (String relationType : filter.getRelationTypes()) {
        if (!relationType.contains("(")) {
          inClause1.value(relationType);
        }
      }
      predicateList.add(inClause1);
    }
    if (filter != null && filter.getLinkType() != null) {
      Join<BidirectionalRelation, AfricinvestEntitySummary> relationOwnerJoin =
          root.join("opposite");

      Join<BidirectionalRelation, Join<DynamicLink, AfricinvestEntitySummary>> secondJoin =
          relationOwnerJoin.join("relationType");

      predicateList.add(
          builder.like(secondJoin.get("originalLink"), "%" + filter.getLinkType() + "%"));
    }
    predicates = predicateList.toArray(predicates);
    return builder.and(predicates);
  }
}
