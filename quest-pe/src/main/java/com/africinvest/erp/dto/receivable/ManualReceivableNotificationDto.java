package com.africinvest.erp.dto.receivable;

import com.africinvest.erp.domain.receivable.ManualReceivableNotification;
import com.africinvest.erp.dto.company.AlertNotificationDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.service.Commons.TaskBuilder;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ManualReceivableNotificationDto extends AlertNotificationDto implements
    TaskBuilder<ManualReceivableNotification, ManualReceivableNotificationDto> {

  private AIUserDto validator;

  @Deprecated
  private AfricinvestEntityDto fund;

  @Deprecated
  private AfricinvestEntityDto company;

  private AfricinvestEntityDto receiver;

  private AfricinvestEntityDto sender;


  private Date paymentDate;

  private Date invoiceDate;

  private ParameterDto type;

  private Double amount;

  private CurrencyDto currency;

  public ManualReceivableNotificationDto() {

  }

}
