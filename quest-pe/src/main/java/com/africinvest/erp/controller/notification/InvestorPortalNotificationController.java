package com.africinvest.erp.controller.notification;

import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.service.notification.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/notifications")
public class InvestorPortalNotificationController {

  private final INotificationService notificationService;

  @GetMapping(value = "/inv-portal/size")
  public ResponseEntity<Map<String, Long>> getPortalNotificationsNumber(Principal principal) {
    try {
      return new ResponseEntity<>(
          notificationService.getNotificationByUserNumber(principal),
          HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }


}
