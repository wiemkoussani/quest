package com.africinvest.erp.service.impl.mailing;

import com.africinvest.erp.converters.mappers.mailing.MailJobMapper;
import com.africinvest.erp.converters.mappers.mailing.MassMailInfoMapper;
import com.africinvest.erp.domain.mailing.MailJob;
import com.africinvest.erp.domain.mailing.MassMailInfo;
import com.africinvest.erp.dto.mailing.MailJobDto;
import com.africinvest.erp.dto.mailing.MassMailInfoDto;
import com.africinvest.erp.enumerations.MailJobStatusEnum;
import com.africinvest.erp.repository.mailing.MailJobRepository;
import com.africinvest.erp.service.mailing.IMailJobService;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MailJobServiceImpl implements IMailJobService {

  public static final int DEFAULT_PROGRESS_FACTOR = 100;
  public static final int PROGRESS_LIMIT = 100;

  private final MailJobRepository mailJobRepository;
  private final MailJobMapper mailJobMapper;
  private final MassMailInfoMapper massMailInfoMapper;

  @Override
  public void addEmailToJob(Long jobId, MassMailInfo email) {
    MailJob job = mailJobRepository.findById(jobId)
        .orElseThrow(() -> new EntityNotFoundException("Job not found"));
    List<MassMailInfo> emails = job.getMailInfos();
    emails.add(email);
    job.setMailInfos(emails);
    email.setMailJob(job);
    email.setMailJobId(jobId);
  }

  @Override
  public List<MailJobDto> updateProgressAndStatus(List<Long> jobIds) {
    List<MailJobDto> mailJobDtoList = new ArrayList<>();
    for (Long jobId : jobIds) {
      MailJob mailJob = mailJobRepository.getReferenceById(jobId);
      List<MassMailInfo> massMailInfoList = mailJob.getMailInfos();
      int numberOfReceivers = massMailInfoList.size();
      int successfulSends = 0;
      for (MassMailInfo massMailInfo : massMailInfoList) {
        if (massMailInfo.getBatchMailReporter() != null && massMailInfo.getBatchMailReporter().isSent()) {
          successfulSends++;
        }
      }
      if (numberOfReceivers > 0) {
        double progress = (double) successfulSends / numberOfReceivers * DEFAULT_PROGRESS_FACTOR;
        DecimalFormat decimalFormat = new DecimalFormat("#.##");
        double progressRoundedValue = Double.parseDouble(decimalFormat.format(progress));
        mailJob.setProgress(progressRoundedValue);
        //setting status
        if (progressRoundedValue < PROGRESS_LIMIT) {
          mailJob.setStatus(MailJobStatusEnum.IN_PROGRESS);
        } else {
          mailJob.setStatus(MailJobStatusEnum.FINISHED);
        }
      }
      mailJobDtoList.add(mailJobMapper.mailJobToMailJobDto(mailJob));
    }
    return mailJobDtoList;
  }

  @Transactional
  @Override
  public List<MassMailInfoDto> getAllMassMailInfoByJob(Long jobId) {
    List<MassMailInfo> massMailInfoList = mailJobRepository.getReferenceById(jobId).getMailInfos();
    return massMailInfoList.stream().map(massMailInfoMapper::massMailInfoToMassMailInfoDto).toList();
  }

  @Override
  public MailJobDto getMailJobById(Long jobId) {
    return mailJobMapper.mailJobToMailJobDto(mailJobRepository.getReferenceById(jobId));
  }

  @Override
  public List<MailJobDto> getAllMailJobs() {
    List<Long> ids = mailJobRepository.findAll().stream().map(MailJob::getId).toList();
    return updateProgressAndStatus(ids);
  }
}
