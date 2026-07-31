package com.africinvest.erp.dto.financial;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialOverviewDto {

  private Double sales;
  private Double ebitda;
  private Double netEquity;
  private Double netDebt;
  private Double totalAssets;
  private Integer numberOfEmployees;

  public FinancialOverviewDto() {

  }
}
