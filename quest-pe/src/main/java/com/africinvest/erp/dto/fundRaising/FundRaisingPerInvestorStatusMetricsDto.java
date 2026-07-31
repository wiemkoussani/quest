package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.enumerations.InvestorStatusEnum;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingPerInvestorStatusMetricsDto {

  private InvestorStatusEnum name;

  private Double amount;

  private Double high;

  private Double low;

  private float amountPercentage;

  public FundRaisingPerInvestorStatusMetricsDto(InvestorStatusEnum investorStatus) {
    this.name = investorStatus;
    this.amount = 0d;
    this.high = 0d;
    this.low = 0d;
  }

  @Override
  public int hashCode() {
    return this.name.hashCode();
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof FundRaisingPerInvestorStatusMetricsDto dto) {
      if (dto.getName().equals(this.name)) {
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
