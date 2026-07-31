package com.africinvest.erp.service.impl.outlook;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.MailConfigurationRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import jakarta.mail.Session;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@RequiredArgsConstructor
public class OutlookUtilsService {

  final MailConfigurationRepository mailConfiguranRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;

  public List<AfricinvestEntityDto> getRelatedToList() {
    List<AfricinvestEntitySummary> relatedToList;
    relatedToList = (List<AfricinvestEntitySummary>) africinvestEntitySummaryRepository.findAll();
    List<AfricinvestEntityDto> relatedToListDto = new ArrayList<>();
    for (AfricinvestEntitySummary entity : relatedToList) {
      if (entity.getType().equals(AfricinvestEntityEnumType.CONTACT) || entity.getType()
          .equals(AfricinvestEntityEnumType.COMPANY) || entity.getType()
          .equals(AfricinvestEntityEnumType.TAG) || entity.getType()
          .equals(AfricinvestEntityEnumType.FUND)) {
        relatedToListDto.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(entity));
      }
    }
    return relatedToListDto;
  }

  public Session getSession(String domain, boolean... isForSave) {
    MailConfiguration mailConfiguration = mailConfiguranRepository.findByDomain(
        domain.toUpperCase());
    Properties props = new Properties();
    props.put("mail.smtp.host", mailConfiguration.getHost());
    props.put("mail.smtp.port", mailConfiguration.getPort());
    props.put("mail.smtp.protocol", mailConfiguration.getProtocol());
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    props.put("mail.debug", "true");
    if (isForSave.length > 0) {
      props.put("mail.imap.ssl.enable", "true");
      props.put("mail.imap.auth.mechanisms", "XOAUTH2");
      props.put("mail.imap.sasl.enable", "true");
      props.put("mail.imap.auth.login.disable", "true");
      props.put("mail.imap.auth.plain.disable", "true");
      props.put("mail.debug", "true");
      props.put("mail.debug.auth", "true");
    }
    return Session.getInstance(props, null);
  }

}
