package com.africinvest.erp.dto.notice;

import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.notice.ReportNoticeContact;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportNoticeContactDto {

  private String fullName;

  private String emails;

  private String phoneNumbers;

  private List<ContactInfo> emailsInfo;

  private List<ContactInfo> phoneNumbersInfo;

  public ReportNoticeContactDto() {
    emailsInfo = new ArrayList<>();
    phoneNumbersInfo = new ArrayList<>();
  }

  @Deprecated
  public ReportNoticeContact toReportNoticeContact() {
    ReportNoticeContact repot = new ReportNoticeContact();
    repot.setEmails(this.getEmails());
    repot.setFullName(this.getFullName());
    repot.setPhoneNumbers(this.getPhoneNumbers());
    return repot;
  }
}
