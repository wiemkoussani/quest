package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.impactData.AccidentIndicatorDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.FinancialTypeDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialAndImpactParametersDto {

  private List<CurrencyDto> currencies;

  private List<FinancialTypeDto> financialType;

  private ParameterDto financialSector;

  private List<ParameterDto> financialStatus;

  private List<AccidentIndicatorDto> impactAccidentIndicators;

  public FinancialAndImpactParametersDto() {
    this.currencies = new ArrayList<CurrencyDto>();
    this.financialType = new ArrayList<FinancialTypeDto>();
    this.financialStatus = new ArrayList<ParameterDto>();
    this.impactAccidentIndicators = new ArrayList<AccidentIndicatorDto>();
  }
}
