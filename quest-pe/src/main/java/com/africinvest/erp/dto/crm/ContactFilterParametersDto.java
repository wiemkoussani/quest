package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactFilterParametersDto {

  private List<RegionDto> regions;

  private List<ParameterDto> types;

  public ContactFilterParametersDto() {
    regions = new ArrayList<RegionDto>();
    types = new ArrayList<ParameterDto>();
  }
}
