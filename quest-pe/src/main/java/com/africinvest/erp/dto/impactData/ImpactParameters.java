package com.africinvest.erp.dto.impactData;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactParameters {

  private List<RegionDto> countries;

  private List<CompanyNameDto> companies;

  public ImpactParameters() {
    super();

    countries = new ArrayList<RegionDto>();
    companies = new ArrayList<CompanyNameDto>();
  }
}
