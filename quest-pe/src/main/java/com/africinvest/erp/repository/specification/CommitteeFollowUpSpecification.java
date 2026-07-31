package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeTopic;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class CommitteeFollowUpSpecification implements FilterSpecification<CommitteeFollowUp> {

  private Long committeeId;

  private Long fundId;
  private Long dealId;

  private Long companyId;

  public CommitteeFollowUpSpecification(Long committeeId, Long fundId, Long dealId,
      Long companyId) {
    this.committeeId = committeeId;
    this.fundId = fundId;
    this.dealId = dealId;
    this.companyId = companyId;
  }


  @Override
  public Predicate toFilterPredicate(Root<CommitteeFollowUp> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {

    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (committeeId != null) {

      Join<CommitteeFollowUp, CommitteeMeeting> committee = root.join("committee", JoinType.LEFT);
      predicateList.add(committee.get("id").in(committeeId));

    }

    if (dealId != null) {

      Join<CommitteeFollowUp, CommitteeTopic> topic = root.join("committeTopic", JoinType.LEFT);
      Join<CommitteeTopic, Deal> deal = topic.join("deal", JoinType.LEFT);

      predicateList.add(deal.get("id").in(dealId));

    }
    if (companyId != null) {

      Join<CommitteeFollowUp, CommitteeTopic> topic = root.join("committeTopic", JoinType.LEFT);
      Join<CommitteeTopic, Deal> deal = topic.join("deal", JoinType.LEFT);
      Join<Deal, Company> company = deal.join("company", JoinType.LEFT);

      predicateList.add(company.get("id").in(companyId));

    }
    if (fundId != null) {

      Join<CommitteeFollowUp, CommitteeTopic> topic = root.join("committeTopic", JoinType.LEFT);
      Join<CommitteeTopic, Deal> deal = topic.join("deal", JoinType.LEFT);
      Join<Deal, InvestmentEntity> firstInvestment = deal.join("firstInvestment", JoinType.LEFT);
      Join<InvestmentEntity, Fund> fund = firstInvestment.join("investmentEntity", JoinType.LEFT);

      predicateList.add(fund.get("id").in(fundId));

    }
    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
