package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.dto.parameter.RatesDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "Rates")
@Audited
@Getter
@Setter
public class Rates {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @ManyToOne
  @JoinColumn(name = "currency_id")
  private Currency currency;

  @ManyToOne
  @JoinColumn(name = "forex_id")
  private Forex forex;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "rate")
  private double rate;

  @Column
  private Integer sortRank;

  @Deprecated
  public RatesDto toRatesDto() {
    RatesDto rates = new RatesDto();
    rates.setRate(this.rate);
    if (this.id != null) {
      rates.setId(this.id);
    }
    if (this.currency != null) {
      rates.setCurrency(this.currency.toCurrencyDto());
    }
    rates.setActive(this.isActive());
    rates.setSortRank(this.sortRank);
    return rates;

  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Rates rates) {
      if (rates.id.equals(this.id)) {
        isEqual = true;
      }
    }
    return isEqual;
  }
}
