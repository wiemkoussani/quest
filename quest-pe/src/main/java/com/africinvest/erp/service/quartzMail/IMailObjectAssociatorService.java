package com.africinvest.erp.service.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailTask;
import java.util.List;

public interface IMailObjectAssociatorService {
  public void associateMailObjectToMailReceiver(
      MailTask mailTask, Long mailReceiverId, String mailReceiverType);

  public void associateMailObjectToMailReceiverList(
      List<MailTask> mailTasks, Long mailReceiverId, String receiver);
}
