package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeTopicSpecification implements FilterSpecification<CommitteeMeeting> {

  private List<Parameter> committeeTypes;

  private Date startDate;

  private Date endDate;

  public CommitteeTopicSpecification(List<Parameter> committeeTypes, Date startDate, Date endDate) {
    this.committeeTypes = committeeTypes;
    this.startDate = startDate;
    this.endDate = endDate;
  }

  @Override
  public Predicate toFilterPredicate(Root<CommitteeMeeting> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (!committeeTypes.isEmpty()) {
      List<Long> committeeTypeIds = committeeTypes.stream().map(Parameter::getId).toList();
      predicateList.add(root.get("committeeMemberType").get("id").in(committeeTypeIds));
    }

    if (startDate != null) {
      predicateList.add(builder.greaterThanOrEqualTo(root.<Date>get("date"), startDate));
    }
    if (endDate != null) {
      predicateList.add(builder.lessThanOrEqualTo(root.<Date>get("date"), endDate));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
