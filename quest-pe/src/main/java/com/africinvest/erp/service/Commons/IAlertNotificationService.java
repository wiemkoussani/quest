package com.africinvest.erp.service.Commons;

import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.dto.commons.AlertNotificationRetrievalDependencies;
import com.africinvest.erp.dto.company.AlertNotificationDto;
import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.enumerations.AlertStatusEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import java.util.List;

public interface IAlertNotificationService {

  List<AlertNotificationDto> getAllNotifications(AlertStateEnum state, int page);


  List<AlertNotification> getAllNotificationsByUser(
          AlertNotificationRetrievalDependencies dependencies);


  AlertNotificationDto getNotificationDetails(Long alertId, GenericAlertTypeEnum alertType);

  void markAsReadAndSeen(Long notificationId);

  void changeNotificationState(Long notificationId, AlertStateEnum alertState);

  void changeNotificationStatus(Long notificationId, AlertStatusEnum alertStatus);
}
