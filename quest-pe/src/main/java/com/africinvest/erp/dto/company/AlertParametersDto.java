package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertParametersDto {

  private List<FundNameDto> funds;

  private List<ParameterDto> types;

  public AlertParametersDto() {
    this.funds = new ArrayList<FundNameDto>();
    this.types = new ArrayList<ParameterDto>();
  }
}
