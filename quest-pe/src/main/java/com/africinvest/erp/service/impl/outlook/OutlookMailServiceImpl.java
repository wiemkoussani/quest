package com.africinvest.erp.service.impl.outlook;

import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.domain.crm.MailConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.company.MeetingRepository;
import com.africinvest.erp.repository.crm.MailConfigurationRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DealStatusRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.outlook.IOutlookMailService;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutlookMailServiceImpl implements IOutlookMailService {

  final MessageNotificationRepository messageNotificationRepository;
  final CompanyRepository companyRepository;
  final DealRepository dealRepository;
  final DealStatusRepository dealStatusRepository;
  final MailConfigurationRepository mailConfiguranRepository;
  final AfricinvestEntityRepository africinvestEntityRepository;
  final MeetingRepository meetingRepository;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final AIUserRepository aiUserRepository;
  private final AIUserMapper aiUserMapper;
  private final OutlookUtilsService outlookUtilsService;

  @Value("${smtp.realmailsender}")
  private String REAL_MAIL_SENDER;
  private String domain;
  private String email;
  private String password;

  @Override
  public boolean loginEmailSender(String email, String password, String domain)
      throws MessagingException {
    try {
      this.domain = domain;
      this.email = email;
      this.password = URLDecoder.decode(password, "UTF-8");
      MailConfiguration mailConfiguration = mailConfiguranRepository.findByDomain(
          domain.toUpperCase());
      Session session = outlookUtilsService.getSession(domain);

      Transport transport = session.getTransport(mailConfiguration.getProtocol());
      transport.connect(mailConfiguration.getHost(), this.email, this.password);
      transport.close();
      return true;
    } catch (MessagingException | UnsupportedEncodingException e) {
      logger.error(e.getMessage());
      return false;
    }
  }

  @Override
  public List<String> getMailSenders() {
    List<String> senders = new ArrayList<>();
    senders.add(REAL_MAIL_SENDER);
    return senders;
  }

  @Override
  public AIUserDto findAIUserByEmail(String email) {
    AIUser user = aiUserRepository.findByEmail(email);
    return aiUserMapper.aiUserToSimpleAIUserDto(user);
  }
}
