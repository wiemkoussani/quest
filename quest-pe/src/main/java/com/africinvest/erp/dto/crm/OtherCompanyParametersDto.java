package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OtherCompanyParametersDto {

  private List<ParameterDto> types = new ArrayList<ParameterDto>();

  private List<RegionDto> countries = new ArrayList<RegionDto>();
}
