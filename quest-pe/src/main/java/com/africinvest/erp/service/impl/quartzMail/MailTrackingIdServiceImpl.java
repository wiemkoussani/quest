package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailReporter;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.enumerations.QuartzStatusEnum;
import com.africinvest.erp.service.quartzMail.IMailReporterService;
import com.africinvest.erp.service.quartzMail.IMailTaskService;
import com.africinvest.erp.service.quartzMail.IMailTrackingIdService;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MailTrackingIdServiceImpl implements IMailTrackingIdService {

  private final IMailReporterService mailReporterService;
  private final IMailTaskService mailTaskService;

  @Override
  public void updateIsOpenedStatus(String trackingPixel) {
    List<MailTask> mailTasks = mailTaskService.findByTrackingId(trackingPixel);
    for (MailTask mailTask : mailTasks) {
      MailReporter mailReporter = mailTask.getMailReporter();
      if (!mailReporter.isBounced()) {
        mailReporter.setQuartzStatus(QuartzStatusEnum.SUCCESS);
        mailReporter.setOpened(true);
        mailReporterService.save(mailReporter);
        break;
      }
    }
  }
}
