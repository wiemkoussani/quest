package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.config.imapServerConfig.ImapServerConfig;
import com.africinvest.erp.service.impl.mailLib.core.UserCredentials;
import com.africinvest.erp.service.impl.mailLib.imap_servers.ovh.OvhImapMailUtil;
import com.africinvest.utils.mailing.GenericMailUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
public class MailUtilFactoryService {

  @Value("${spring.mail.username}")
  String senderAddress;

  @Value("${spring.mail.password}")
  String password;

  @Value("${spring.mail.receiver.port}")
  private Integer port;

  @Value("${spring.mail.receiver.protocol}")
  private String protocol;

  public GenericMailUtil getMailUtil(String host) {
    GenericMailUtil genericMailUtil;
    if (host.equals("ssl0.ovh.net")) {
      ImapServerConfig imapServerConfig = new ImapServerConfig(host, port, protocol);
      UserCredentials userCredentials = new UserCredentials(senderAddress, password);
      genericMailUtil = new OvhImapMailUtil(imapServerConfig, userCredentials);
      return genericMailUtil;
    }
    return null;
  }
}
