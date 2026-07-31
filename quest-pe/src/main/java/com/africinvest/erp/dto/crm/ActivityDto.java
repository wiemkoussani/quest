package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivityDto implements MergeMailingTagReplacement {

  private Long id;

  private Long introducedDate;

  private ParameterDto type;

  private List<ContactNameDto> externalParticipants = new ArrayList<ContactNameDto>();

  private List<AIUserDto> internalParticipants = new ArrayList<AIUserDto>();

  private List<AfricinvestEntityDto> relatedTo = new ArrayList<AfricinvestEntityDto>();

  private AfricinvestEntityDto introducer;

  private String subject;

  private String notes;

  private Boolean fundRaising;

  private List<DocumentDto> documents = new ArrayList<DocumentDto>();

  private FundNameDto fund;

  private boolean sendInvitation;

  private String invitationSender;

  private ExternalEventDto externalEvent;

  private Long permissionLevel = 0L;

  private Long missionId;

  private boolean multipleDays;

  private Date introducedTime;

  private Date concludedDate;

  private Date concludedTime;

  private boolean physicalActivity;

  private String typeRelatedLink;

  private boolean relatedToExternalCalendar;

  private ExternalCalendarDto externalCalendar;

  @Override
  public int hashCode() {
    return (int) (this.id ^ (this.id >>> 32));
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof ActivityDto activity) {
      if (activity.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  public boolean isSendInvitation() {
    return sendInvitation;
  }

  public void setSendInvitation(boolean sendInvitation) {
    this.sendInvitation = sendInvitation;
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("event")) {
      return getType().getValue();
    }
    if (mergeTag.getTagName().equals("fund")) {
      String funds = "";
      if (getFund() != null) {
        funds += getFund().getName() + ", ";
      } else {
        funds = "-";
      }
      return funds;
    }
    if (mergeTag.getTagName().equals("introducedDate")) {
      return new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(introducedDate);
    }
    if (mergeTag.getTagName().equals("subject")) {
      return subject != null && subject.length() > 0 ? subject : "-";
    }
    if (mergeTag.getTagName().equals("relatedTo")) {
      String relatedTo = "";
      for (AfricinvestEntityDto contact : this.relatedTo) {
        relatedTo += contact.getName() + ", ";
      }
      return relatedTo;
    }
    if (mergeTag.getTagName().equals("participants")) {
      String participants = "";
      if (externalParticipants != null) {
        for (ContactNameDto contact : externalParticipants) {
          participants += contact.getFirstName() + " " + contact.getLastName() + ", ";
        }
      }
      if (internalParticipants != null) {
        for (AIUserDto user : internalParticipants) {
          participants += user.getFirstName() + " " + user.getLastName() + ", ";
        }
      }
      return participants;
    }
    return "";
  }
}
