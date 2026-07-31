package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.commons.PushNotificationSeeable;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DynamicMoreInformationRequest extends Task implements PushNotificationSeeable, MergeMailingTagReplacement {

  @Column
  private String answer;

  @Column
  private boolean currentMoreInformationRequest = true;

  @ManyToOne
  private AIUser concerned;

  @Column
  private String requestText;

  @Column(name = "seen", columnDefinition = "boolean default false")
  private boolean seen = false;

  @ManyToOne
  private DynamicValidationRequest dynamicValidationRequest;

  public DynamicMoreInformationRequest() {
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if(mergeTag.getTagName().equals("validator")){
      return getCreatedBy().constructFullName();
    }
    if(mergeTag.getTagName().equals("applicant")){
      return getConcerned().constructFullName();
    }
    if(mergeTag.getTagName().equals("applicantEmail")){
      return getConcerned().getEmail();
    }
    if(mergeTag.getTagName().equals("validatorEmail")){
      return getCreatedBy().getEmail();
    }
    if(mergeTag.getTagName().equals("requestedStatus")){
      return getDynamicValidationRequest().getRequestedStatus().getLabel();
    }
    if(mergeTag.getTagName().equals("dealName")){
      return getDynamicValidationRequest().getDynamicStatusModificationRequest()
              .getDeal()
              .getDealName();
    }
    if(mergeTag.getTagName().equals("requestText")){
      return getRequestText();
    }
    if(mergeTag.getTagName().equals("answerText")){
      return getAnswer();
    }
    if(mergeTag.getTagName().equals("requestApplicant")){
      return getDynamicValidationRequest().getCreatedBy().constructFullName();
    }
    return "";
  }
}
