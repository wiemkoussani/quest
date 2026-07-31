package com.africinvest.erp.service.impl.mailing;

import com.africinvest.erp.domain.mailing.MailJob;
import com.africinvest.erp.domain.mailing.MassMailInfo;
import com.africinvest.erp.dto.mailing.MailInfoDto;
import com.africinvest.erp.enumerations.MailJobStatusEnum;
import com.africinvest.erp.repository.mailing.MailJobRepository;
import com.africinvest.erp.repository.mailing.MassMailInfoRepository;
import com.africinvest.erp.service.mailing.IMailJobService;
import com.africinvest.erp.service.mailing.IMailSendingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class MailSendingServiceImpl implements IMailSendingService {

  private final MassMailInfoRepository massMailInfoRepository;
  private JobLauncher jobLauncher;
  private Job emailSenderJob;
  private IMailJobService mailJobService;
  private MailJobRepository mailJobRepository;

  public MailSendingServiceImpl(JobLauncher jobLauncher,
      Job emailSenderJob, IMailJobService mailJobService,
      MassMailInfoRepository massMailInfoRepository, MailJobRepository mailJobRepository) {
    this.massMailInfoRepository = massMailInfoRepository;
    this.jobLauncher = jobLauncher;
    this.emailSenderJob = emailSenderJob;
    this.mailJobService = mailJobService;
    this.mailJobRepository = mailJobRepository;
  }

  @Transactional
  @Override
  public Long saveMailInfo(MailInfoDto mailInfo) {
    //create Job
    Long jobId = createMailJobObject(mailInfo);
    List<MassMailInfo> massMailInfo = mailInfo.getReceiversIds().stream()
        .map(contactId -> {
          MassMailInfo mail = new MassMailInfo();
          mail.setContactId(contactId);
          mailJobService.addEmailToJob(jobId, mail);
          return mail;
        }).toList();
    this.massMailInfoRepository.saveAll(massMailInfo);
    return jobId;
  }

  @Async
  @Override
  public void launchJob(Long jobId) {
    try {
      JobParameters jobParameters = new JobParametersBuilder()
          .addString("timestamp", String.valueOf(System.currentTimeMillis()))
          .addLong("jobId", jobId)
          .toJobParameters();
      jobLauncher.run(emailSenderJob, jobParameters);
    } catch (Exception e) {
      log.error("Exception occurred during job execution", e);
    }
  }

  @Transactional
  public Long createMailJobObject(MailInfoDto mailInfo) {
    MailJob mailJob = new MailJob();
    LocalDateTime currentDateTime = LocalDateTime.now();
    Date currentDate = Date.from(currentDateTime.atZone(ZoneId.systemDefault()).toInstant());

    mailJob.setCreationDate(currentDate);
    mailJob.setStatus(MailJobStatusEnum.INITIATED);
    mailJob.setProgress(0.0);
    mailJob.setTemplateId(mailInfo.getTemplateId());
    mailJob.setSubject(mailInfo.getSubject());
    mailJobRepository.save(mailJob);

    return mailJob.getId();
  }
}
