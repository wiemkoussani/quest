package com.africinvest.erp.dto.commons;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserNotificationDto {

  private Long size;

  private List<NotificationDto> partialNotifications;

  public UserNotificationDto() {
  }
}
