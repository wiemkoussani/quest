package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.domain.quartzMail.MailReceiver;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.repository.quartzMail.MailReceiverRepository;
import com.africinvest.erp.service.quartzMail.IMailObjectAssociatorService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MailObjectAssociator implements IMailObjectAssociatorService {
  private final MailReceiverRepository mailReceiverRepository;

  @Override
  public void associateMailObjectToMailReceiver(
      MailTask mailTask, Long mailReceiverId, String mailReceiverType) {
    MailObject mailObject = mailTask.getMailObject();
    MailReceiver mailReceiver =
        mailReceiverRepository.findMailReceiverByTypeAndId(mailReceiverType, mailReceiverId);
    mailReceiver.getMailObjects().add(mailObject);
    mailReceiverRepository.save(mailReceiver);
  }

  @Override
  public void associateMailObjectToMailReceiverList(
      List<MailTask> mailTasks, Long mailReceiverId, String receiver) {
    MailReceiver mailReceiver =
        mailReceiverRepository.findMailReceiverByTypeAndId(receiver, mailReceiverId);
    mailReceiver.getMailObjects().addAll(mailTasks.stream().map(ms -> ms.getMailObject()).toList());
    mailReceiverRepository.save(mailReceiver);
  }
}
