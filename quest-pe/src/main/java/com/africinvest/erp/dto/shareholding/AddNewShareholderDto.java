package com.africinvest.erp.dto.shareholding;

import com.africinvest.erp.enumerations.ShareholdingEventTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddNewShareholderDto {

  private ShareholdingEventTypeEnum eventType;

  private ShareholderDto2 shareholder;

  private Double amount;

}
