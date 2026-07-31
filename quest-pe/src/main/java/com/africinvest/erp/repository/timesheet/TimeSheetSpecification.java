package com.africinvest.erp.repository.timesheet;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.timeSheet.MonthlyTimeSheet;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.timesheet.TimeSheetReportingFilter;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

public class TimeSheetSpecification implements Specification<MonthlyTimeSheet> {

  TimeSheetReportingFilter filter;

  public TimeSheetSpecification(TimeSheetReportingFilter filter) {
    this.filter = filter;
  }

  @Override
  public Predicate toPredicate(Root<MonthlyTimeSheet> root, CriteriaQuery<?> criteriaQuery,
      CriteriaBuilder criteriaBuilder) {
    List<Predicate> predicateList = new ArrayList<>();

    Join<MonthlyTimeSheet, AIUser> collaborator = root.join("collaborator", JoinType.LEFT);
    Join<AIUser, Parameter> position = collaborator.join("position", JoinType.LEFT);
    if (!filter.getCollaboratorList().isEmpty()) {
      predicateList.add(collaborator.get("id").in(filter.getCollaboratorList()));
    }
    if (!filter.getMonths().isEmpty()) {
      predicateList.add(root.get("month").in(filter.getMonths()));
    }
    if (!filter.getPositions().isEmpty()) {
      predicateList.add(position.get("id").in(filter.getPositions()));
    }
    if (filter.getYear() != null) {
      predicateList.add(criteriaBuilder.equal(root.get("year"), filter.getYear()));
    }
    return criteriaBuilder.and(predicateList.toArray(new Predicate[0]));
  }
}
