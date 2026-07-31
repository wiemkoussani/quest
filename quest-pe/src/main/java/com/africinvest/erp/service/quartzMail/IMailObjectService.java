package com.africinvest.erp.service.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.utils.mailing.Mail;

public interface IMailObjectService {
  MailObject saveMailObjectIfNotSaved(Mail mail);
}
