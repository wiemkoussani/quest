package com.africinvest.erp.controller.mailing;

import com.africinvest.erp.service.quartzMail.IMailTrackingIdService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MailTrackingController {

  private final IMailTrackingIdService mailTrackingServiceId;

  @GetMapping("/track/{trackingId}/pixel")
  public void trackEmail(@PathVariable String trackingId) {
    mailTrackingServiceId.updateIsOpenedStatus(trackingId);
  }
}
