package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CoInvestorParametersDto {

  private List<CurrencyDto> currencies;

  private List<ParameterDto> instruments;

  public CoInvestorParametersDto() {
    this.currencies = new ArrayList<CurrencyDto>();
  }
}
