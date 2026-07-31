package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertNotification;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.enumerations.SpecificAlertTypeEnum;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlertNotificationFactory<T> {

  private final AlertNotificationService alertNotificationService;


  @Transactional
  public List<AlertNotification> createNotifications(SpecificAlertTypeEnum alertType, T wrapper) {
    List<AlertNotification> notifications = new ArrayList<>();
    if (alertType.equals(SpecificAlertTypeEnum.MANUAL)) {
      if (wrapper instanceof Alert alert) {
        notifications = alertNotificationService.toManualAlertNotification(alert);
      }
      if (wrapper instanceof Receivable receivable) {
        notifications = alertNotificationService.toManualReceivableNotification(receivable);
      }
    }
    return notifications;
  }
}
