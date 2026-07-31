package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FeesParameters {

  private List<ParameterDto> classifications;

  private List<CurrencyDto> currencies;

  private List<ParameterDto> subTypes;

  public FeesParameters() {
    this.currencies = new ArrayList<CurrencyDto>();
    this.classifications = new ArrayList<ParameterDto>();
    this.subTypes = new ArrayList<>();
  }
}
