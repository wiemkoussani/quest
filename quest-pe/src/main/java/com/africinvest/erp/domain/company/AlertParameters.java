package com.africinvest.erp.domain.company;

import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertParameters {

  private List<CompanyNameDto> companies;

  private List<ParameterDto> types;

  private List<RegionDto> countries;

  public AlertParameters() {
    companies = new ArrayList<CompanyNameDto>();
    types = new ArrayList<ParameterDto>();
    countries = new ArrayList<RegionDto>();
  }
}
