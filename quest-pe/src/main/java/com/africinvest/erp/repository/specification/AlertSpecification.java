package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.repository.commons.FilterSpecification;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class AlertSpecification implements FilterSpecification<Alert> {

  List<AfricinvestEntity> relatedTo;
  private AlertFilter alertFilter;
  private List<Long> companies;
  private List<Long> funds;
  private List<Long> types;
  private String alertType;


  public AlertSpecification(AlertFilter alertFilter, List<Long> companies, List<Long> funds, List<Long> types, String alertType,
      List<AfricinvestEntity> relatedTo) {
    this.alertFilter = alertFilter;
    this.companies = companies;
    this.funds = funds;
    this.types = types;
    this.alertType = alertType;
    this.relatedTo = relatedTo;
  }


  @Override
  public Predicate toFilterPredicate(Root<Alert> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (alertFilter.getEndDate() != null) {
      predicateList.add(builder.lessThanOrEqualTo(root.get("endDate"), (Comparable) alertFilter.getEndDate()));
    }
    if (!funds.isEmpty()) {
      predicateList.add(root.get("fund").in(funds));
    }
    if (!types.isEmpty()) {
      predicateList.add(root.get("type").in(types));
    }
    if (!relatedTo.isEmpty()) {
      Join<Alert, AfricinvestEntity> relatedToJoin = root.join("relatedTo");
      List<Long> relatedToIds = relatedTo.stream().map(AfricinvestEntity::getId).toList();
      predicateList.add(relatedToJoin.get("id").in(relatedToIds));
    }
    if (!companies.isEmpty()) {
      predicateList.add(root.get("company").in(companies));
    }
    if (alertFilter.getStartDate() != null) {
      predicateList.add(builder.greaterThanOrEqualTo(root.get("startDate"), (Comparable) alertFilter.getStartDate()));
    }
    if (alertType.equalsIgnoreCase("previous")) {
      predicateList.add(builder.lessThanOrEqualTo(root.get("startDate"), new Date()));
    }
    if (alertType.equalsIgnoreCase("upComing")) {
      predicateList.add(builder.greaterThanOrEqualTo(root.get("startDate"), new Date()));
    }
    if (alertFilter.getDealId() != null) {
      Join<Alert, Company> company = root.join("company", JoinType.LEFT);
      Join<Company, Deal> deals = company.join("deals", JoinType.LEFT);
      predicateList.add(builder.equal(deals.get("id"), alertFilter.getDealId()));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
