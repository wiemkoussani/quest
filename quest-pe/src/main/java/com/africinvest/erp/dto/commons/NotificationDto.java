package com.africinvest.erp.dto.commons;

import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.enumerations.NotificationTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationDto {

  private String description;

  private Date date;

  private Long id;

  private boolean opened;

  private NotificationStatusEnum status;

  private NotificationTypeEnum type;

  private String title;


}
