package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

public class ActivitySpecification implements FilterSpecification<Activity> {

  String displayActivityParam;
  Date startDate;
  Date endDate;
  List<Parameter> types;
  List<Long> relatedTo;
  Set<Long> relatedOrExtParticipantsIds;


  public ActivitySpecification(String displayActivityParam, Date startDate, Date endDate,
      List<Parameter> types,
      List<Long> relatedTo, Set<Long> relatedOrExtParticipantsIds
  ) {
    this.displayActivityParam = displayActivityParam;
    this.startDate = startDate;
    this.endDate = endDate;
    this.types = types;
    this.relatedTo = relatedTo;
    this.relatedOrExtParticipantsIds = relatedOrExtParticipantsIds;
  }


  @Override
  public Predicate toFilterPredicate(Root<Activity> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    query.orderBy(builder.desc(root.get("id")));
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (startDate != null) {
      predicateList.add(builder.greaterThanOrEqualTo(
          builder.function("DATE", Date.class, root.get("creationDate")),
          startDate
      ));
    }
    if (endDate != null) {
      predicateList.add(builder.lessThanOrEqualTo(
          builder.function("DATE", Date.class, root.get("creationDate")),
          endDate
      ));
    }
    if (!types.isEmpty()) {
      predicateList.add(root.get("type").in(types));
    }

    if (!relatedTo.isEmpty()) {
      Join<Activity, AfricinvestEntitySummary> relatedToJoin = root.join("relatedTo");
      predicateList.add(relatedToJoin.get("id").in(relatedTo));
    }

    if (!relatedOrExtParticipantsIds.isEmpty()) {
      Predicate extParticipantsPredicate = root.join("extParticipants", JoinType.LEFT).get("id").in(relatedOrExtParticipantsIds);
      Predicate relatedToPredicate = root.join("relatedTo", JoinType.LEFT).get("id").in(relatedOrExtParticipantsIds);
      predicateList.add(builder.or(extParticipantsPredicate, relatedToPredicate));
    }

    if (displayActivityParam.equals("previous")) {
      predicateList.add(builder.lessThan(root.<Date>get("introducedDate"), new Date()));
    }
    if (displayActivityParam.equals("upComing")) {
      predicateList.add(builder.greaterThan(root.<Date>get("introducedDate"), new Date()));
    }
    return builder.and(predicateList.toArray(new Predicate[0]));

  }
}
