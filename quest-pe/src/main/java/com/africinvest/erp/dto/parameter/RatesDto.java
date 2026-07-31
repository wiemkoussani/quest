package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Rates;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RatesDto {

  private boolean active;

  private CurrencyDto currency;

  private Long id;

  private double rate;

  private Integer sortRank;

  public RatesDto() {
    this.active = true;
  }

  @Deprecated
  public Rates toRates() {
    Rates rates = new Rates();
    rates.setRate(this.rate);
    if (this.id != null) {
      rates.setId(this.id);
    }
    if (this.currency != null) {
      rates.setCurrency(this.currency.toCurrency());
    }
    rates.setActive(this.isActive());
    rates.setSortRank(this.sortRank);
    return rates;
  }
}
