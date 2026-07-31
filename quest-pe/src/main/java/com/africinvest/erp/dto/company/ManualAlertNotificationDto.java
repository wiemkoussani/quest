package com.africinvest.erp.dto.company;

import com.africinvest.erp.domain.company.ManualAlertNotification;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Commons.TaskBuilder;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ManualAlertNotificationDto extends AlertNotificationDto implements
    TaskBuilder<ManualAlertNotification, ManualAlertNotificationDto> {

  private AIUserDto validator;

  private AfricinvestEntityDto fund;

  private AfricinvestEntityDto company;

  private Date endDate;

  public ManualAlertNotificationDto() {

  }

  public AIUserDto getValidator() {
    return validator;
  }

  public void setValidator(AIUserDto validator) {
    this.validator = validator;
  }

  public AfricinvestEntityDto getFund() {
    return fund;
  }

  public void setFund(AfricinvestEntityDto fund) {
    this.fund = fund;
  }

  public AfricinvestEntityDto getCompany() {
    return company;
  }

  public void setCompany(AfricinvestEntityDto company) {
    this.company = company;
  }

  public Date getEndDate() {
    return endDate;
  }

  public void setEndDate(Date endDate) {
    this.endDate = endDate;
  }

}
