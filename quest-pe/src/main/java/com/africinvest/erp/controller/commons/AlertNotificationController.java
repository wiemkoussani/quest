package com.africinvest.erp.controller.commons;

import com.africinvest.erp.dto.company.AlertNotificationDto;
import com.africinvest.erp.enumerations.AlertStateEnum;
import com.africinvest.erp.enumerations.AlertStatusEnum;
import com.africinvest.erp.enumerations.GenericAlertTypeEnum;
import com.africinvest.erp.service.Commons.IAlertNotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/alert-notifications")
public class AlertNotificationController {

  private final IAlertNotificationService alertNotificationService;


  @GetMapping()
  public ResponseEntity<List<AlertNotificationDto>> getAlertNotifications(
      @RequestParam(name = "state", required = false, defaultValue = "ALL") String alertNotificationState,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page
  ) {
    return new ResponseEntity<>(
        alertNotificationService.getAllNotifications(AlertStateEnum.valueOf(alertNotificationState),
            page), HttpStatus.OK);
  }

  @GetMapping(value = "/details/{notificationId}")
  public ResponseEntity<AlertNotificationDto> getNotificationDetails(
      @PathVariable Long notificationId,
      @RequestParam(name = "genericType") GenericAlertTypeEnum alertType) {
    return new ResponseEntity<>(
        alertNotificationService.getNotificationDetails(notificationId, alertType), HttpStatus.OK);
  }

  @PostMapping(value = "/mark-as-read-and-seen/{notificationId}")
  public void markNotificationAsReadAndSeen(@PathVariable Long notificationId) {
    alertNotificationService.markAsReadAndSeen(notificationId);
  }

  @PostMapping(value = "/state/{notificationId}")
  public ResponseEntity<Void> changeNotificationState(@PathVariable Long notificationId,
      @RequestParam(name = "state") AlertStateEnum alertState) {
    alertNotificationService.changeNotificationState(notificationId, alertState);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/status/{notificationId}")
  public ResponseEntity<Void> changeNotificationStatus(@PathVariable Long notificationId,
      @RequestParam(name = "status") AlertStatusEnum alertStatus) {
    alertNotificationService.changeNotificationStatus(notificationId, alertStatus);
    return new ResponseEntity<>(HttpStatus.OK);
  }


}
