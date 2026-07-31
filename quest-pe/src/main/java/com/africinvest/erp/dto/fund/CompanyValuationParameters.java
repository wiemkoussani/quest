package com.africinvest.erp.dto.fund;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

public class CompanyValuationParameters {

  @Setter
  @Getter
  private List<ParameterDto> valuationMethodList;

  public CompanyValuationParameters() {
    this.valuationMethodList = new ArrayList<>();
  }

}
