package com.africinvest.erp.dto.shareholding;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IndirectRecordsByEventDto {

  private ShareholdingEventDto event;

  private Double numberOfShares;

  private Double sharesPercentage;
}
