package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EventParametersDto {

  private List<ParameterDto> eventTypes;

  private List<RegionDto> locations;

  public EventParametersDto() {
    this.eventTypes = new ArrayList<ParameterDto>();
    this.locations = new ArrayList<RegionDto>();
  }
}
