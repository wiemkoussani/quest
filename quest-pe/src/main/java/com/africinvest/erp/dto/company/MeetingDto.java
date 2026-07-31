package com.africinvest.erp.dto.company;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class MeetingDto implements MergeMailingTagReplacement {

  private List<DocumentDto> attachments;

  private Long id;

  private Long meetingDate;

  private String subject;

  private ParameterDto type;

  private MeetingCategoryDto category;

  private String invitationSender;

  private List<AfricinvestEntityDto> participants;
  private boolean sendInvitation;

  public MeetingDto() {
    this.participants = new ArrayList<AfricinvestEntityDto>();
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("event")) {
      return getType().getValue();
    }
    if (mergeTag.getTagName().equals("subject")) {
      return subject != null && subject.length() > 0 ? subject : "-";
    }
    if (mergeTag.getTagName().equals("introducedDate")) {
      return new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(meetingDate);
    }
    if (mergeTag.getTagName().equals("participants")) {
      String participants = "";
      for (AfricinvestEntityDto contact : this.participants) {
        participants += contact.getName() + ", ";
      }
      return participants;
    }
    return "";
  }
}
