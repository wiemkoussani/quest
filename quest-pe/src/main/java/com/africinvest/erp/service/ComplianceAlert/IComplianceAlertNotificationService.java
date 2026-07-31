package com.africinvest.erp.service.ComplianceAlert;

import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.utils.constants.TimeConstants;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public interface IComplianceAlertNotificationService<T> {


  void notify(Long ComplianceAlertId, List<T> toBeAdded, List<T> toBeRemoved);


  void sendEmailNow(ComplianceAlert complianceAlert, List<T> list, boolean add);

  default void sendEmailAfterDelay(ComplianceAlert complianceAlert, List<T> list, boolean add,
      Long delayInMillis) {
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    executor.schedule(() -> this.sendEmailNow(complianceAlert, list, add), delayInMillis,
        TimeUnit.MILLISECONDS);
  }

  default boolean inTimeRange(Long timeStart, Long timeEnd) {
    Long dayInMillis = TimeConstants.DAY;
    Long time = System.currentTimeMillis() % dayInMillis;
    timeStart = timeStart % dayInMillis;
    timeEnd = timeEnd % dayInMillis;
    if (timeEnd <= timeStart) {
      timeEnd += dayInMillis;
    }
    if ((time > timeStart && time < timeEnd) || (time + dayInMillis) < timeEnd) {
      return true;
    } else {
      return false;
    }
  }

  void removeNotificationsByEntityId(Long entityId);

}
