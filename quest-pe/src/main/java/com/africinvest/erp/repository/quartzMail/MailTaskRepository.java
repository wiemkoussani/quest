package com.africinvest.erp.repository.quartzMail;

import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.domain.quartzMail.MailTask;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface MailTaskRepository extends JpaRepository<MailTask, Long> {
  @Query("SELECT  m FROM MailTask m WHERE m.calledClass <> ?1")
  List<MailTask> findAllExcludingCalledClass(String calledClass);

  @Query("SELECT m FROM MailTask m  WHERE m.mailObject.trackingId = ?1")
  List<MailTask> findByTrackingId(String trackingId);

  @Query("SELECT m FROM MailTask m WHERE m.mailObject = ?1 and m.calledClass!=?2")
  Page<MailTask> findByMailObjectWithoutCalledClass(
      MailObject mailObject, String calledClass, Pageable pageable);
}
