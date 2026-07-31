package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import java.util.ArrayList;
import java.util.List;

import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CapitalCallAndDistParametersDto {

  List<InvestorNameDto> investors;

  List<InvestorCashflowTypeDto> typeCashflow;

  private List<CurrencyDto> currencies;

  public CapitalCallAndDistParametersDto() {
    this.investors = new ArrayList<InvestorNameDto>();
    this.typeCashflow = new ArrayList<InvestorCashflowTypeDto>();
    this.currencies = new ArrayList<CurrencyDto>();
  }
}
