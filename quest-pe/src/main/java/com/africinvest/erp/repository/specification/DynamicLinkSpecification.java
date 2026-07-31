package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class DynamicLinkSpecification implements FilterSpecification<DynamicLink> {

  private DynamicRelationDto filter;
  private Long contactId;
  private List<String> linkTypes;

  public DynamicLinkSpecification(Long contactId, DynamicRelationDto filter) {
    this.contactId = contactId;
    this.filter = filter;
  }

  @Override
  public Predicate toFilterPredicate(
      Root<DynamicLink> root, CriteriaQuery<?> query, CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<>();
    Predicate[] predicates = new Predicate[0];

    if (linkTypes != null) {
      linkTypes.forEach(
          linkType -> predicateList.add(builder.like(root.get("linkType"), "%" + linkType + "%")));
    } else {
      Join<DynamicLink, AfricinvestEntitySummary> entitySummaryJoin = root.join("entitySummary");
      predicateList.add(builder.equal(entitySummaryJoin.get("id"), contactId));

      if (filter != null && filter.getEntityName() != null && filter.getEntityName().length() > 0) {
        predicateList.add(builder.like(root.get("entityName"), "%" + filter.getEntityName() + "%"));
      }
      if (filter != null && filter.getLinkType() != null) {
        predicateList.add(builder.like(root.get("linkType"), "%" + filter.getLinkType() + "%"));
      }
      if (filter != null && filter.getEntityType() != null) {
        predicateList.add(builder.equal(root.get("entityType"), filter.getEntityType()));
      }

      if (filter != null && filter.getEntityTypes() != null && !filter.getEntityTypes().isEmpty()) {
        CriteriaBuilder.In<AfricinvestEntityEnumType> inClause = builder.in(root.get("entityType"));
        for (String entityType : filter.getEntityTypes()) {
          inClause.value(AfricinvestEntityEnumType.valueOf(entityType));
        }
        predicateList.add(inClause);
      }
      if (filter != null
          && filter.getRelationTypes() != null
          && !filter.getRelationTypes().isEmpty()) {
        CriteriaBuilder.In<String> inClause = builder.in(root.get("linkType"));
        CriteriaBuilder.In<String> inClause2 = builder.in(root.get("linkSubType"));

        for (String relationType : filter.getRelationTypes()) {
          if (!relationType.contains("(")) {
            inClause.value(relationType);
            predicateList.add(inClause);

          } else {
            inClause.value(relationType.substring(0, relationType.indexOf("(")));
            inClause2.value(
                relationType.substring(relationType.indexOf("(") + 1, relationType.indexOf(")")));
            predicateList.add(inClause);
            predicateList.add(inClause2);
          }
        }
      }
    }

    predicates = predicateList.toArray(predicates);
    return builder.and(predicates);
  }
}
