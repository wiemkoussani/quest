package com.africinvest.erp.dto.task;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ManualTaskFactoryWrapper {

  private String subject;

  private AIUser createdBy;

  private String description;

  private List<AIUser> assignees;

  public ManualTaskFactoryWrapper(Deal deal, AIUser createdBy, List<AIUser> assignees) {
    this.subject = "Deletion request for the Deal : " + deal.getDealShortName();
    this.createdBy = createdBy;
    this.description = "Request created by " + createdBy.getFullName() + " to delete the deal "
        + deal.getDealShortName();
    this.setAssignees(assignees);
  }

  public ManualTaskFactoryWrapper(Document document, AIUser createdBy, List<AIUser> assignees) {
    this.subject = "Deletion request for the Deal Document : " + document.getName();
    this.createdBy = createdBy;
    this.description =
        "Request created by " + createdBy.getFullName() + " to delete the deal document "
            + document.getName();
    this.setAssignees(assignees);
  }

  public ManualTaskFactoryWrapper(Fund fund, AIUser createdBy, List<AIUser> assignees) {
    this.subject = "Deletion request for the Fund : " + fund.getShortName();
    this.createdBy = createdBy;
    this.description = "Request created by " + createdBy.getFullName() + " to delete the fund "
        + fund.getShortName();
    this.setAssignees(assignees);
  }

  public ManualTaskFactoryWrapper(String relatedTo, AIUser createdBy, List<AIUser> assignees) {
    this.subject = "New access right configuration for the " + relatedTo;
    this.createdBy = createdBy;
    this.description = "Request created by " + createdBy.getFullName()
        + " to save new access rights configuration for the " + relatedTo;
    this.setAssignees(new ArrayList<>(assignees));
  }
}
