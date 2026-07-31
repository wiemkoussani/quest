package com.africinvest.erp.dto.investor;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class InvestorVehiclesDto {

  private InvestorDto investor;

  private List<InvestorVehicleDto> vehicles;

  public InvestorVehiclesDto() {
    this.vehicles = new ArrayList<>();
  }


}
