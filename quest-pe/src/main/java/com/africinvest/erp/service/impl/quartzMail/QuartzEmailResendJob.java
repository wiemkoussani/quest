package com.africinvest.erp.service.impl.quartzMail;

import static com.africinvest.erp.config.QuartzConstants.MAX_RETRY;

import com.africinvest.erp.converters.mappers.MailMapper;
import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.domain.quartzMail.MailReporter;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.enumerations.QuartzStatusEnum;
import com.africinvest.erp.service.quartzMail.IMailReporterService;
import com.africinvest.erp.service.quartzMail.IMailTaskService;
import com.africinvest.utils.mailing.IMailSender;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

public class QuartzEmailResendJob implements Job {

  Logger logger = LoggerFactory.getLogger(this.getClass());
  @Autowired
  private IMailTaskService mailTaskService;
  @Autowired
  private IMailSender mailSender;
  @Autowired
  private IMailReporterService mailReporterService;
  @Autowired
  private MailMapper mailMapper;
  @Autowired
  private OvhImapMailUtilServiceImpl ovhImapMailUtilService;

  @Override
  @Transactional
  public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
    try {
      if (ovhImapMailUtilService.isMailUtilActive()) {
        this.checkTaskStatusAndResendMail();
      }
    } catch (MessagingException | IOException e) {
      logger.info(
          """
              Quartz Encountered an Error while resending your Mails
              Dear Developer Don't worry we will resend later""");
    }
  }

  public void checkTaskStatusAndResendMail() throws MessagingException, IOException {
    logger.info("Quartz is checking your MailTasks");

    List<MailTask> mailTasks =
        mailTaskService.findAllMailTaskExcludingCalledClass(getCurrentClassName());
    MailReporter mailReporter;
    Integer currentMailReporterExecutionCounter;
    Collections.shuffle(mailTasks);
    for (MailTask mailTask : mailTasks) {
      mailReporter = mailTask.getMailReporter();
      currentMailReporterExecutionCounter = mailReporter.getExecutionCount();
      if (couldQuartzExecuteFirstSteps(mailReporter)) {
        this.updateMailReporterForQuartzNextStep(mailReporter, currentMailReporterExecutionCounter);
        this.recheckMailReporterStatus(mailReporter, mailTask);
      } else {
        this.executeQuartzFinalStep(mailTask, mailReporter);
      }
    }
  }

  private void recheckMailReporterStatus(MailReporter mailReporter, MailTask mailTask)
      throws MessagingException, IOException {
    if (mailReporter.isOpened()) {
      mailReporter.setQuartzStatus(QuartzStatusEnum.SUCCESS);
      saveUpdatedMailReporter(mailReporter);
      saveCurrentTaskInstance(mailTask);
    } else {
      if (isMailNotYetBounced(mailReporter)) {
        recheckInBoxAndUpdateIsBounced(mailReporter, mailTask.getMailObject());
        saveUpdatedMailReporter(mailReporter);
        saveCurrentTaskInstance(mailTask);
      } else {
        resendMailAndUpdateMailReporter(mailReporter, mailTask.getMailObject());
        mailReporter.setNumberOfSent(mailReporter.getNumberOfSent() + 1);
        saveUpdatedMailReporter(mailReporter);
      }
    }
  }

  private void updateMailReporterForQuartzNextStep(
      MailReporter mailReporter, Integer currentMailReporterExecutionCounter) {
    mailReporter.setQuartzStatus(QuartzStatusEnum.PENDING);
    mailReporter.setExecutionCount(currentMailReporterExecutionCounter + 1);
  }

  private void saveCurrentTaskInstance(MailTask mailTask) {
    MailTask currentTaskInstance =
        new MailTask(
            getCurrentClassName(),
            new Date(),
            mailTask.getMailObject(),
            mailTask.getMailReporter());
    mailTaskService.save(currentTaskInstance);
  }

  private boolean isMailNotYetBounced(MailReporter mailReporter) {
    return !mailReporter.isBounced() && mailReporter.isSent();
  }

  private void recheckInBoxAndUpdateIsBounced(MailReporter mailReporter, MailObject mailObject)
      throws MessagingException, IOException {

    mailReporter.setBounced(
        ovhImapMailUtilService
            .getGenericMailUtil()
            .isMailBounced(mailMapper.MailObjectToMail(mailObject)));
  }

  private void resendMailAndUpdateMailReporter(MailReporter mailReporter, MailObject mailObject) {
    MailTask mailTaskResult;
    mailTaskResult =
        mailSender.sendContactMailFromClass(
            mailMapper.MailObjectToMail((mailObject)), getCurrentClassName());
    mailReporter.setSent(mailTaskResult.getMailReporter().isSent());
    mailReporter.setBounced(mailTaskResult.getMailReporter().isBounced());
    mailReporter.setOpened(mailTaskResult.getMailReporter().isOpened());
  }

  private boolean couldQuartzExecuteFirstSteps(MailReporter mailReporter) {
    return mailReporter.getExecutionCount() < MAX_RETRY
        && mailReporter.getQuartzStatus() != QuartzStatusEnum.SUCCESS
        && mailReporter.getQuartzStatus() != QuartzStatusEnum.NOT_TRACKED
        && mailReporter.getQuartzStatus() != QuartzStatusEnum.NOT_SENT;
  }

  public String getCurrentClassName() {
    return this.getClass().getSimpleName() + ".java";
  }

  private void executeQuartzFinalStep(MailTask mailTask, MailReporter mailReporter) {
    if (isFinalTry(mailReporter)) {
      mailReporter.setExecutionCount(MAX_RETRY + 1);
      if (isMailSent(mailReporter)) {
        mailReporter.setQuartzStatus(QuartzStatusEnum.SUCCESS);
      } else {
        mailReporter.setQuartzStatus(QuartzStatusEnum.FAILED);
      }
      mailReporterService.save(mailReporter);
      saveCurrentTaskInstance(mailTask);
    }
  }

  private boolean isMailSent(MailReporter mailReporter) {
    return !(!mailReporter.isSent() || mailReporter.isBounced());
  }

  private boolean isFinalTry(MailReporter mailReporter) {
    return mailReporter.getExecutionCount().equals(MAX_RETRY);
  }

  private void saveUpdatedMailReporter(MailReporter mailReporter) {
    mailReporterService.save(mailReporter);
  }
}