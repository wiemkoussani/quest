package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.domain.investor.Investor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingPerInvestorMetricsDto {

  private Long id;

  private String name;

  private Double amount;

  private Double high;

  private Double low;

  private float amountPercentage;

  public FundRaisingPerInvestorMetricsDto(Investor investor) {
    this.id = investor.getId();
    String investorName = investor.getSummary().getName();
    this.name = investorName;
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
    if (obj instanceof FundRaisingPerInvestorMetricsDto dto) {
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
