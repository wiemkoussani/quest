package com.africinvest.erp.dto.commons;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PushNotificationMessage {

  private String eventName;
  private String message;

  public PushNotificationMessage() {
  }

  public PushNotificationMessage(String eventName, String message) {
    this.eventName = eventName;
    this.message = message;
  }
}
