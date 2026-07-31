package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.domain.fund.Fund;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingPerFundMetricsDto {

  private Long id;

  private String name;

  private Double amount;

  private Double high;

  private Double low;

  private float amountPercentage;

  public FundRaisingPerFundMetricsDto(Fund fund) {
    this.id = fund.getId();
    this.name = fund.getShortName();
    this.amount = 0d;
    this.high = 0d;
    this.low = 0d;
  }

  @Override
  public int hashCode() {
    return this.id.intValue();
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof FundRaisingPerFundMetricsDto dto) {
      if (dto.getId().equals(this.id)) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  public void addAmounts(Double amount, Double high, Double low) {
    this.amount += amount;
    this.high += high;
    this.low += low;
  }

}
