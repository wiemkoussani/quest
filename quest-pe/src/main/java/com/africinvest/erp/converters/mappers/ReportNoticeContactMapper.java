package com.africinvest.erp.converters.mappers;


import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.notice.ReportNoticeContact;
import com.africinvest.erp.dto.notice.ReportNoticeContactDto;
import com.africinvest.utils.constants.RegexConstants;
import java.util.ArrayList;
import java.util.List;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfig.class)
public interface ReportNoticeContactMapper {

  int PHONE_NUMBER_MIN_LENGTH = 3;
  int MIN_EMAIL_LENGTH = 3;

  ReportNoticeContact reportNoticeContactDtoToReportNoticeContact(ReportNoticeContactDto reportNoticeContactDto);

  ReportNoticeContactDto reportNoticeContactToReportNoticeContactDto(ReportNoticeContact reportNoticeContact);

  @AfterMapping
  default void completeReportNoticeContactDto(@MappingTarget ReportNoticeContactDto reportNoticeContactDto,
      ReportNoticeContact reportNoticeContact) {
    String[] emails = reportNoticeContactDto.getEmails().split(RegexConstants.EMAIL_DELIMITER);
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
    reportNoticeContactDto.setEmailsInfo(emailsInfo);
    String[] phNumbers = reportNoticeContactDto.getPhoneNumbers().split(RegexConstants.EMAIL_DELIMITER);
    List<ContactInfo> phonesInfo = new ArrayList<>();
    for (int i = 0; i < phNumbers.length; i++) {
      if (phNumbers[i].length() > PHONE_NUMBER_MIN_LENGTH) {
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
    reportNoticeContactDto.setPhoneNumbersInfo(phonesInfo);
  }
}
