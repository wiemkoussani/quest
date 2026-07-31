package com.africinvest.erp.dto.investor;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvestorPortalFundChartPerformanceDto {

  private int year;

  private String fundShortName;

  private double distributedCapital;

  private double residualValue;

  private double totalContribution;

  public InvestorPortalFundChartPerformanceDto(int year, String fundShortName) {
    this.year = year;
    this.fundShortName = fundShortName;
  }
}
