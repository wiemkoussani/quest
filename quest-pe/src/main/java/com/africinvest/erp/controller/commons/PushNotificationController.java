package com.africinvest.erp.controller.commons;

import com.africinvest.erp.service.Commons.IPushNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/push-notifications")
public class PushNotificationController {

  private final IPushNotificationService pushNotificationService;

  @RequestMapping(value = "/listen", consumes = MediaType.ALL_VALUE)
  public SseEmitter listenToPushNotification() {
    return this.pushNotificationService.createEventEmitter();
  }

  @RequestMapping(value = "/company-portal/listen", consumes = MediaType.ALL_VALUE)
  public SseEmitter listenToPushNotificationByCompanyPortal() {
    return this.pushNotificationService.createEventEmitterByCompanyPortal();
  }
  @RequestMapping(value = "/investor-portal/listen", consumes = MediaType.ALL_VALUE)
  public SseEmitter listenToPushNotificationByInvestorPortal() {
    return this.pushNotificationService.createEventEmitterByInvestorPortal();
  }

}
