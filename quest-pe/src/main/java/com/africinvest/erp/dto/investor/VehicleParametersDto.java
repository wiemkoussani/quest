package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class VehicleParametersDto {

  private List<ParameterDto> vehicleType;
  private List<AfricinvestEntityDto> investors;

  public VehicleParametersDto() {
    this.vehicleType = new ArrayList<>();
    this.investors = new ArrayList<>();
  }
}
