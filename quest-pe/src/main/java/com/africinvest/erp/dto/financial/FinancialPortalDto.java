package com.africinvest.erp.dto.financial;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialPortalDto {

  private FinancialOverviewDto financialsasAtEntry;
  private FinancialOverviewDto financialsasOfDateExit;
  private Double multipleEbitda;
  private Double priceEarning;
  private Double priceToBook;

  public FinancialPortalDto() {
    financialsasAtEntry = new FinancialOverviewDto();
    financialsasOfDateExit = new FinancialOverviewDto();
  }
}
