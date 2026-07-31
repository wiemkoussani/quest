package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailReporter;
import com.africinvest.erp.repository.quartzMail.MailReporterRepository;
import com.africinvest.erp.service.quartzMail.IMailReporterService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MailReporterServiceImpl implements IMailReporterService {
  private final MailReporterRepository mailReporterRepository;

  @Override
  public MailReporter save(MailReporter mailReporter) {
    return mailReporterRepository.save(mailReporter);
  }
}
