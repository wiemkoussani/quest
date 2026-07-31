package com.africinvest.erp.service.mailing;

import com.africinvest.erp.dto.mailing.MailInfoDto;

public interface IMailSendingService {

  Long saveMailInfo(MailInfoDto mailInfo);

  void launchJob(Long jobId);
}
