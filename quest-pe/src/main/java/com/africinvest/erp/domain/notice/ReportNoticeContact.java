package com.africinvest.erp.domain.notice;

import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.dto.notice.ReportNoticeContactDto;
import com.africinvest.utils.constants.RegexConstants;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class ReportNoticeContact {

  public static final int MIN_EMAIL_LENGTH = 3;
  public static final int MIN_PHONE_NUMBER_LENGTH = 3;
  private String fullName;

  private String emails;

  private String phoneNumbers;

  @Deprecated
  public ReportNoticeContactDto toReportNoticeContactDto() {
    ReportNoticeContactDto dto = new ReportNoticeContactDto();
    dto.setEmails(this.getEmails());
    dto.setFullName(this.getFullName());
    dto.setPhoneNumbers(this.getPhoneNumbers());
    String[] emails = dto.getEmails().split(RegexConstants.EMAIL_DELIMITER);
    List<ContactInfo> emailsInfo = new ArrayList<>();
    for (int i = 0; i < emails.length; i++) {
      if (emails[i].length() > MIN_EMAIL_LENGTH) {
        ContactInfo eInfo = new ContactInfo();
        if (i == 0) {
          eInfo.setMain(true);
          eInfo.setValue(emails[0]);
          eInfo.setExclusive(false);
          emailsInfo.add(eInfo);
          continue;
        }
        eInfo.setMain(false);
        eInfo.setValue(emails[i]);
        eInfo.setExclusive(false);
        emailsInfo.add(eInfo);
      }
    }
    dto.setEmailsInfo(emailsInfo);

    String[] phNumbers = dto.getPhoneNumbers().split(RegexConstants.EMAIL_DELIMITER);
    List<ContactInfo> phonesInfo = new ArrayList<>();
    for (int i = 0; i < phNumbers.length; i++) {
      if (phNumbers[i].length() > MIN_PHONE_NUMBER_LENGTH) {
        ContactInfo info = new ContactInfo();
        if (i == 0) {
          info.setMain(true);
          info.setValue(phNumbers[0]);
          info.setExclusive(false);
          phonesInfo.add(info);
          continue;
        }
        info.setMain(false);
        info.setValue(phNumbers[i]);
        info.setExclusive(false);
        phonesInfo.add(info);
      }
    }
    dto.setPhoneNumbersInfo(phonesInfo);
    return dto;
  }
}
