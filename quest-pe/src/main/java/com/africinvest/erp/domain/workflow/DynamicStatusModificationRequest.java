package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DynamicStatusModificationRequest implements MergeMailingTagReplacement {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @ManyToOne
  private AIUser applicant;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @ManyToOne
  private Status requestedStatus;

  @Column
  private Boolean validated;

  @Column
  private Date date;

  @OneToOne(fetch = FetchType.LAZY)
  private ChecklistData checkListData;

  @ManyToOne
  @JoinColumn
  private TransitionItem transitionItem;

  public DynamicStatusModificationRequest() {
    this.date = new Date();
  }

  public DynamicStatusModificationRequest(AIUser applicant, Deal deal, Status requestedStatus,
      TransitionItem transitionItem) {
    this.applicant = applicant;
    this.deal = deal;
    this.requestedStatus = requestedStatus;
    this.transitionItem = transitionItem;
    this.date = new Date();
  }

  public DynamicStatusModificationRequest(AIUser applicant, Deal deal, Status requestedStatus,
      TransitionItem transitionItem, ChecklistData checklistData) {
    this.applicant = applicant;
    this.deal = deal;
    this.requestedStatus = requestedStatus;
    this.transitionItem = transitionItem;
    this.date = new Date();
    this.checkListData = checklistData;
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("applicant")) {
      return getApplicant().constructFullName();
    }
    if (mergeTag.getTagName().equals("applicantEmail")) {
      return getApplicant().getEmail();
    }
    if (mergeTag.getTagName().equals("currentStatus")) {
      return getDeal().getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getLabel();
    }
    if (mergeTag.getTagName().equals("dealName")) {
      return getDeal().getName();
    }
    if (mergeTag.getTagName().equals("requestedStatus")) {
      return getRequestedStatus().getLabel();
    }
    return "";
  }
}
