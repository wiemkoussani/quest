package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.task.DeliverableTaskRequest;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.criteria.*;

public class TaskSpecification implements FilterSpecification<DeliverableTaskRequest> {

  private List<Long> dealIds;

  private Date sendDate;


  public TaskSpecification(List<Long> dealIds
  ) {
    this.dealIds = dealIds;
  }

  public TaskSpecification(List<Long> dealIds, Date sendDate) {
    this.dealIds = dealIds;
    this.sendDate = sendDate;
  }

  @Override
  public Predicate toFilterPredicate(Root<DeliverableTaskRequest> root, CriteriaQuery<?> query, CriteriaBuilder builder) {
    query.orderBy(builder.desc(root.get("id")));
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (dealIds != null && !dealIds.isEmpty()) {

      Join<DeliverableTaskRequest, Company> companyJoin = root.join("includedCompanies", JoinType.LEFT);
      Join<Company, Deal> dealJoin = companyJoin.join("deals", JoinType.LEFT);
      predicateList.add(dealJoin.get("id").in(dealIds));
    }

    if (sendDate != null) {
      predicateList.add(builder.equal(
          builder.function("DATE", Date.class, root.get("lastSendingDate")),
          sendDate
      ));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));

  }
}
