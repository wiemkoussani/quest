package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundCashflowParametersDto {

  private List<ParameterDto> exitType;

  private List<InvestementCashflowTypeDto> investmentCashflowType;

  private List<ParameterDto> valuationMethod;

  private List<CurrencyDto> currencies;

  private List<ParameterDto> cashflowStages;

  private List<ParameterDto> options;

  public FundCashflowParametersDto() {
    this.exitType = new ArrayList<ParameterDto>();
    this.investmentCashflowType = new ArrayList<InvestementCashflowTypeDto>();
    this.valuationMethod = new ArrayList<ParameterDto>();
    this.currencies = new ArrayList<>();
    this.cashflowStages = new ArrayList<ParameterDto>();
    this.options = new ArrayList<ParameterDto>();
  }
}
