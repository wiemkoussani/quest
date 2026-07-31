package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorProfileParametersDto {

  private List<ParameterDto> investorCategory;

  private List<RegionDto> regions;

  public InvestorProfileParametersDto() {
    this.investorCategory = new ArrayList<ParameterDto>();
    this.regions = new ArrayList<RegionDto>();
  }

}
