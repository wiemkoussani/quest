package com.africinvest.utils.mailing;

import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.dto.commons.ICalItems;

import java.io.File;
import java.util.List;
import java.util.Map;

public interface IMailSender {


  MailTask sendContactMailFromClass(Mail mail,String calledClass);

  public String constructMailBody(String templatePath, Map<String, String> templateVariables);

  public File constructICalFile(ICalItems item);
  MailTask sendMailFromClass(Mail mail,String calledClass);

  List<MailTask> sendMailFromClassToMany(String[] addresses,Mail mail,String calledClass);
  List<MailTask> sendContactMailFromClassToMany(String[] addresses,Mail mail,String calledClass);

}
