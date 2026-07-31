package com.africinvest.erp.dto.deal.overview;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class CashInOutDto {

  private boolean cashIn;

  private boolean cashOut;

  private Double cashInAmount;

  private Double cashOutAmount;

  private String anticipatedOwnership;

}
