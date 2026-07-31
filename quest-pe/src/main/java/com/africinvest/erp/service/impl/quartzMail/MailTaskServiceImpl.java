package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.converters.mappers.MailMapper;
import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.domain.quartzMail.MailReporter;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.enumerations.QuartzStatusEnum;
import com.africinvest.erp.repository.quartzMail.MailTaskRepository;
import com.africinvest.erp.service.quartzMail.IMailObjectService;
import com.africinvest.erp.service.quartzMail.IMailReporterService;
import com.africinvest.erp.service.quartzMail.IMailTaskService;
import com.africinvest.utils.mailing.GenericMailUtil;
import com.africinvest.utils.mailing.Mail;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MailTaskServiceImpl implements IMailTaskService {
  private final MailTaskRepository mailTaskRepository;
  private final IMailObjectService mailObjectService;
  private final IMailReporterService mailReporterService;
  private final OvhImapMailUtilServiceImpl ovhImapMailUtilService;
  private final MailMapper mailMapper;
  Logger logger = LoggerFactory.getLogger(this.getClass());

  public MailTask createTaskWithCalledClass(Mail mail, String calledClass) {

    MailReporter mailReporter = new MailReporter(false, false, false);
    MailObject mailObject = mailObjectService.saveMailObjectIfNotSaved(mail);
    return new MailTask(calledClass, new Date(), mailObject, mailReporter);
  }

  @Override
  public MailTask updateAndCheckMailBounced(MailTask mailTask) {

    GenericMailUtil genericMailUtil;
    MailObject mailObject = mailTask.getMailObject();
    Mail mail = mailMapper.MailObjectToMail(mailObject);
    MailReporter mailReporter = mailTask.getMailReporter();
    if (!ovhImapMailUtilService.isMailUtilActive()) {
      mailTask.getMailReporter().setExecutionCount(0);
      mailTask.getMailReporter().setQuartzStatus(QuartzStatusEnum.NOT_TRACKED);
      return mailTask;
    }
    genericMailUtil = ovhImapMailUtilService.getGenericMailUtil();
    try {
      genericMailUtil.connect();
      mailReporter.setSent(true);
      mailReporter.setBounced(genericMailUtil.isMailBounced(mail));
      mailReporter.setExecutionCount(0);
      mailReporter.setQuartzStatus(QuartzStatusEnum.PENDING);
      mailTask.setMailReporter(mailReporter);
    } catch (MessagingException | IOException e) {
      mailReporter.setBounced(false);
      logger.info("Error occurred in the mail Server ");
    }
    return mailTask;
  }

  public MailTask save(MailTask mailTask) {
    MailReporter savedMailReporter = mailReporterService.save(mailTask.getMailReporter());
    mailTask.setMailReporter(savedMailReporter);
    return mailTaskRepository.save(mailTask);
  }

  @Transactional
  public List<MailTask> findAllMailTaskExcludingCalledClass(String calledClass) {
    return mailTaskRepository.findAllExcludingCalledClass(calledClass);
  }

  @Override
  public List<MailTask> findByTrackingId(String trackingId) {
    return mailTaskRepository.findByTrackingId(trackingId);
  }
}
