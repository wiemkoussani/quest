package com.africinvest.erp.service.mailing;

import com.africinvest.erp.domain.mailing.MassMailInfo;
import com.africinvest.erp.dto.mailing.MailJobDto;
import com.africinvest.erp.dto.mailing.MassMailInfoDto;
import java.util.List;

public interface IMailJobService {

  void addEmailToJob(Long jobId, MassMailInfo email);

  List<MailJobDto> updateProgressAndStatus(List<Long> jobIds);

  List<MassMailInfoDto> getAllMassMailInfoByJob(Long jobId);

  MailJobDto getMailJobById(Long jobId);

  List<MailJobDto> getAllMailJobs();
}