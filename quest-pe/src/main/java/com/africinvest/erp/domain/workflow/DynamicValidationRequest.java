package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.commons.PushNotificationSeeable;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
@Getter
@Setter
public class DynamicValidationRequest extends Task implements PushNotificationSeeable, MergeMailingTagReplacement {

  @Column
  private boolean hasMoreInformationRequest;

  @ManyToOne
  private Status requestedStatus;

  @ManyToOne
  private DynamicStatusModificationRequest dynamicStatusModificationRequest;

  @ManyToOne
  private WorkflowInstance workflowInstance; // equivalent of process attribute in ValidationRequest class

  @ManyToOne
  private AIUser validator;

  @Column
  private String rejectionMessage;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  public DynamicValidationRequest() {
  }

  public Boolean getHasMoreInformationRequest() {
    return hasMoreInformationRequest;
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("validator")) {
      return getValidator().constructFullName();
    }
    if (mergeTag.getTagName().equals("validatorEmail")) {
      return getValidator().getEmail();
    }
    if (mergeTag.getTagName().equals("applicant")) {
      return getCreatedBy().constructFullName();
    }
    if (mergeTag.getTagName().equals("applicantEmail")) {
      return getCreatedBy().getEmail();
    }
    if (mergeTag.getTagName().equals("dealId")) {
      return getDynamicStatusModificationRequest().getDeal().getId().toString();
    }
    if (mergeTag.getTagName().equals("dealName")) {
      return getDynamicStatusModificationRequest().getDeal().getName();
    }
    if (mergeTag.getTagName().equals("requestedStatus")) {
      return getDynamicStatusModificationRequest().getRequestedStatus()
          .getLabel();
    }
    if (mergeTag.getTagName().equals("reasonOfRejection")) {
      return getRejectionMessage();
    }
    return "";
  }
}
