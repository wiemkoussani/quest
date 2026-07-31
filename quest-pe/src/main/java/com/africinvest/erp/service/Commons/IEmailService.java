package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.commons.EmailDependencies;
import java.util.Date;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;

public interface IEmailService {

  void addScheduledEmail(EmailDependencies dependencies, Date submissionDate);

  @Async
  void sendNow(String title, Runnable sendLogic);

  @Scheduled(cron = "${cron.emails.at.07}")
  @Scheduled(cron = "${cron.emails.at.12}")
  @Scheduled(cron = "${cron.emails.at.17}")
  void scheduledEmailAndNotificationRoutine();
}
