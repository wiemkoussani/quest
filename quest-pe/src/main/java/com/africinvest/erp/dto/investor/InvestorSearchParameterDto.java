package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorSearchParameterDto {

  private List<ParameterDto> categories;

  private List<RegionDto> regions;

  public InvestorSearchParameterDto() {
    this.regions = new ArrayList<RegionDto>();
  }
}
