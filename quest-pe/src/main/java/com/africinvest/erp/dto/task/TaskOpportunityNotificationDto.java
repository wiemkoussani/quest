package com.africinvest.erp.dto.task;

import com.africinvest.erp.dto.userManagement.CompanyPortalUserDto;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TaskOpportunityNotificationDto {

  private Long id;

  private String description;

  private Date date;

  private Boolean seen;

  private Boolean opened;

  private String title;

  private NotificationStatusEnum status;

  private CompanyPortalUserDto user;
}
