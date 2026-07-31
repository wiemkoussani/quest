package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorVehicleNameDto extends InvestorNameDto {

  private Long id;

  private String name;

  private ParameterDto type;

  public InvestorVehicleNameDto() {
    super();
  }
}
