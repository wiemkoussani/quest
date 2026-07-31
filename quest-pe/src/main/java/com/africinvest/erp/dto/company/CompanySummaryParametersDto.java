package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CompanySummaryParametersDto {

  private List<ParameterDto> otherTypes = new ArrayList<ParameterDto>();

  private List<ParameterDto> dealTypes = new ArrayList<>();

  private List<ParameterDto> investorTypes = new ArrayList<ParameterDto>();

  private List<RegionDto> countries = new ArrayList<RegionDto>();

  private List<OfficeDto> offices = new ArrayList<>();

}
