package com.africinvest.erp.service.mailing;

import com.africinvest.erp.domain.mailing.MailJob;
import com.africinvest.erp.domain.mailing.MassMailInfo;
import com.africinvest.erp.domain.mailing.TrackingPixel;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.dto.mailing.ContactMassMailDto;
import com.africinvest.erp.dto.mailing.MailTemplateDto;
import com.africinvest.erp.repository.mailing.MailJobRepository;
import com.africinvest.erp.repository.mailing.TrackingPixelRepository;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.annotation.BeforeStep;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class BatchProcessor implements ItemProcessor<MassMailInfo, MassMailInfo> {

  @Autowired
  IMailSender mailSender;
  @Autowired
  IMailTemplateService templateService;
  @Autowired
  IMailingMergeTagsService mergeTagsService;
  @Autowired
  IContactService contactService;
  @Autowired
  TrackingPixelRepository trackingPixelRepository;
  @Autowired
  MailJobRepository mailJobRepository;
  private JobParameters jobParameters;

  @BeforeStep
  public void beforeStep(StepExecution stepExecution) {
    jobParameters = stepExecution.getJobExecution().getJobParameters();
  }

  @Override
  public MassMailInfo process(MassMailInfo massMailInfo) throws Exception {
    String calledClass = this.getClass().getSimpleName();
    Long jobId = jobParameters.getLong("jobId");
    Long mailJobId = massMailInfo.getMailJobId();
    MailJob mailJob = mailJobRepository.getReferenceById(jobId);

    if (jobId != null && jobId.equals(mailJobId)) {
      Long templateId = mailJob.getTemplateId();
      ContactMassMailDto contact = contactService.getContactForMassMailById(
          massMailInfo.getContactId());
      String subject = mailJob.getSubject();
      if (contact.getEmail() != null) {
        Mail mail = createMail(contact, templateId, subject, massMailInfo.getId());

        massMailInfo.setEmailAddress(contact.getEmail());
        MailTask mailTask = mailSender.sendContactMailFromClass(mail, calledClass);
        massMailInfo.setBatchMailReporter(mailTask.getMailReporter());
        massMailInfo.setIsSent(true);
      }
    }
    return massMailInfo;
  }

  public Mail createMail(ContactMassMailDto contact, Long templateId, String subject, Long mailId) {
    MailTemplateDto template = templateService.getTemplate(templateId);
    String emailList;
    emailList = contact.getEmail();
    //merge tags process
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, contact);
    //tracking process
    String trackingId = UUID.randomUUID().toString();
    TrackingPixel trackingPixel = new TrackingPixel(trackingId);
    trackingPixel.setMailId(mailId);
    trackingPixelRepository.save(trackingPixel);
    String trackedMailBodyWithMergeTags = addTrackingPixelToBody(mailBodyWithMergeTags, trackingId);

    Mail mail = new Mail();
    mail.setMailTo(emailList);
    mail.setMailSubject(subject);
    mail.setMailContent(trackedMailBodyWithMergeTags);
    return mail;
  }

  private String addTrackingPixelToBody(String body, String trackingId) {

    String trackingPixelUrl = "http://localhost:8080/quest-pe/v2/track/" + trackingId + "/pixel";

    return body + "<img src=\"" + trackingPixelUrl + "\" alt=\"\" />";
  }

}
