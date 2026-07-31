package com.africinvest.erp.service.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.utils.mailing.Mail;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IMailTaskService {

  MailTask createTaskWithCalledClass(Mail mail, String calledClass);

  MailTask updateAndCheckMailBounced(MailTask mailTask);

  MailTask save(MailTask mailTask);

  @Query("SELECT mt FROM MailTask mt " +
      "JOIN FETCH mt.mailObject mo " +
      "JOIN FETCH mt.mailReporter mr " +
      "WHERE mt.calledClass != :className OR mt.calledClass IS NULL")
  List<MailTask> findAllMailTaskExcludingCalledClass(@Param("className") String className);

  List<MailTask> findByTrackingId(String trackingId);
}
