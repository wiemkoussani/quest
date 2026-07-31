package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Forex;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ForexDto {

  private boolean active;

  private CurrencyDto currency;

  private Date date;

  private Long id;

  private List<RatesDto> rates;

  private Integer sortRank;

  public ForexDto() {
    this.active = true;
    this.rates = new ArrayList<RatesDto>();
  }

  @Deprecated
  public Forex toForex() {
    Forex forex = new Forex();
    if (this.id != null) {
      forex.setId(this.id);
    }
    if (this.date != null) {
      forex.setDate(this.date);
    }
    if (this.currency != null) {
      forex.setCurrency(this.currency.toCurrency());
    }
    forex.setActive(this.isActive());
    forex.setSortRank(this.sortRank);
    return forex;
  }

}
