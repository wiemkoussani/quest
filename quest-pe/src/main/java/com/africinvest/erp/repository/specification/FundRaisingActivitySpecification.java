package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class FundRaisingActivitySpecification implements FilterSpecification<Activity> {

  List<Long> investors;
  List<Long> funds;
  Date date;

  public FundRaisingActivitySpecification(List<Long> investors, List<Long> funds, Date date) {

    this.investors = investors;
    this.funds = funds;
    this.date = date;

  }

  @Override
  public Predicate toFilterPredicate(Root<Activity> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (!investors.isEmpty() && !funds.isEmpty()) {
      Join<Activity, AfricinvestEntity> investor = root.join("relatedTo");
      Join<Activity, AfricinvestEntity> fund = root.join("relatedTo");

      predicateList.add(builder.and(investor.get("id").in(investors), fund.get("id").in(funds)));
    } else if (!investors.isEmpty() || !funds.isEmpty()) {
      Join<Activity, AfricinvestEntity> investor = root.join("relatedTo");
      Join<Activity, AfricinvestEntity> fund = root.join("relatedTo");

      predicateList.add(builder.or(investor.get("id").in(investors), fund.get("id").in(funds)));
    }
    if (date != null) {
      predicateList.add(builder.equal(root.get("introducedDate").as(java.sql.Date.class), date));

    }

    predicateList.add(builder.isTrue(root.get("fundRaising").as(Boolean.class)));

    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
