package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.service.quartzMail.IOvhImapMailUtilService;
import com.africinvest.utils.mailing.GenericMailUtil;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Getter
@Service
@RequiredArgsConstructor
public class OvhImapMailUtilServiceImpl implements IOvhImapMailUtilService {

  private final MailUtilFactoryService mailUtilFactory;

  private boolean isMailUtilActive = false;

  @Value("${spring.mail.host}")
  private String host;

  private GenericMailUtil genericMailUtil;

  @PostConstruct
  void setCredentials() {
    this.setConnexionForSpecificMailClient();
  }

  public void setConnexionForSpecificMailClient() {
    this.genericMailUtil = this.mailUtilFactory.getMailUtil(host);
    if (this.genericMailUtil != null) {
      this.isMailUtilActive = true;
    }
  }
}
