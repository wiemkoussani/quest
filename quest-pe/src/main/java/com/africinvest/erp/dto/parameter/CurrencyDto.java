package com.africinvest.erp.dto.parameter;

import com.africinvest.erp.domain.parameter.Currency;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@EqualsAndHashCode
public class CurrencyDto {

  private boolean active;

  private Long id;

  private String name;

  private boolean reference;

  private boolean defaultCurrency;

  private Integer sortRank;

  public CurrencyDto(Long id, String name) {
    this.id = id;
    this.name = name;
  }

  public CurrencyDto() {
    this.active = true;
  }

  @Deprecated
  public Currency toCurrency() {
    Currency curr = new Currency();
    if (this.id != null) {
      curr.setId(this.id);
    }
    if (this.name != null) {
      curr.setName(this.name);
    }
    curr.setActive(this.isActive());
    curr.setReference(this.isReference());
    curr.setDefaultCurrency(this.defaultCurrency);
    //curr.setModifiableCurrency(this.modifiableCurrency);
    curr.setSortRank(this.sortRank);
    return curr;
  }
}
