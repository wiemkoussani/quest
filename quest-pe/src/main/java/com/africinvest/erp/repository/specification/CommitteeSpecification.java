package com.africinvest.erp.repository.specification;

import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.committee.CommitteeParticipant;
import com.africinvest.erp.domain.committee.CommitteeTopic;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.repository.commons.FilterSpecification;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Parameter;
import jakarta.persistence.criteria.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommitteeSpecification implements FilterSpecification<CommitteeMeeting> {

  private Date startDate;

  private List<Long> locations;

  private List<Long> participantsIds;

  private List<Long> committeeTypes;

  private Long dealId;

  private List<Long> deals;

  private List<Long> funds;

  private Long companyId;

  private Long fundId;

  public CommitteeSpecification(Date startDate, List<Long> locations,
      List<Long> participants, List<Long> types, Long dealId,
      List<Long> deals, List<Long> funds) {
    this.startDate = startDate;
    this.locations = locations;
    this.participantsIds = participants;
    this.committeeTypes = types;
    this.dealId = dealId;
    this.deals = deals;
    this.funds = funds;
  }

  public CommitteeSpecification(Date startDate, List<Long> locations,
      List<Long> participants, List<Long> types, Long dealId,
      List<Long> deals, List<Long> funds, Long companyId, Long fundId) {
    this.startDate = startDate;
    this.locations = locations;
    this.participantsIds = participants;
    this.committeeTypes = types;
    this.dealId = dealId;
    this.deals = deals;
    this.funds = funds;
    this.companyId = companyId;
    this.fundId = fundId;
  }

  @Override
  public Predicate toFilterPredicate(Root<CommitteeMeeting> root, CriteriaQuery<?> query,
      CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<Predicate>();

    if (startDate != null) {
      predicateList.add(builder.equal(root.<Date>get("date"), startDate));
    }

    if (!locations.isEmpty()) {

      Join<CommitteeMeeting, Parameter> location = root.join("committeeLocation", JoinType.LEFT);
      predicateList.add(location.get("id").in(locations));
    }

    if (!participantsIds.isEmpty()) {
      Join<CommitteeMeeting, CommitteeParticipant> participants = root.join(
          "committeeParticipants");
      Join<CommitteeParticipant, AIUser> user = participants.join(
          "user");
      predicateList.add(user.get("id").in(participantsIds));
    }

    if (dealId != null) {

      Join<CommitteeMeeting, Deal> deal = root.join("deal", JoinType.LEFT);
      predicateList.add(deal.get("id").in(dealId));

    }

    if (!deals.isEmpty()) {
      Join<CommitteeMeeting, CommitteeTopic> topics = root.join("topics");
      Join<CommitteeTopic, Deal> deal = topics.join("deal");
      predicateList.add(deal.get("id").in(deals));
    }

    if (!funds.isEmpty()) {
      Join<CommitteeMeeting, AfricinvestEntitySummary> fund = root.join("fund");
      predicateList.add(fund.get("id").in(funds));
    }

    if (!committeeTypes.isEmpty()) {
      Join<CommitteeMeeting, com.africinvest.erp.domain.parameter.Parameter> deal = root.join(
          "committeeMemberType", JoinType.LEFT);
      predicateList.add(deal.get("id").in(committeeTypes));

    }

    if (companyId != null) {
      Join<CommitteeMeeting, Deal> deal = root.join("deal", JoinType.LEFT);
      Join<Deal, Company> company = deal.join("company", JoinType.LEFT);
      predicateList.add(builder.equal(company.get("id"), companyId));
    }

    if (fundId != null) {
      Join<CommitteeMeeting, AfricinvestEntitySummary> fund = root.join("fund", JoinType.LEFT);
      predicateList.add(builder.equal(fund.get("id"), fundId));
    }

    return builder.and(predicateList.toArray(new Predicate[0]));
  }
}
