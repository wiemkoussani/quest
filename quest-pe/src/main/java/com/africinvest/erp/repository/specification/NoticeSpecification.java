package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class NoticeSpecification implements FilterSpecification<Notice> {

  List<Long> funds;
  private Date fromDate;
  private Date toDate;

  public NoticeSpecification(List<Long> funds, Date fromDate, Date toDate) {
    this.funds = funds;
    this.fromDate = fromDate;
    this.toDate = toDate;
  }

  @Override
  public Predicate toFilterPredicate(Root<Notice> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();
    if (!funds.isEmpty()) {
      Join<Notice, Fund> fund = root.join("fund");
      predicateList.add(fund.get("id").in(funds));
    }
    if (fromDate != null) {
      predicateList.add(builder.greaterThanOrEqualTo(root.<Date>get("dueDate"), fromDate));
    }
    if (toDate != null) {
      predicateList.add(builder.lessThanOrEqualTo(root.<Date>get("dueDate"), toDate));
    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }

}
