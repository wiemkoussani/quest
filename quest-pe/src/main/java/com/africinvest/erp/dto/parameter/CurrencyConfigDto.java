package com.africinvest.erp.dto.parameter;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CurrencyConfigDto {

  private CurrencyDto referenceCurrency;

  private CurrencyDto defaultCurrency;

  public CurrencyConfigDto() {
  }
}
