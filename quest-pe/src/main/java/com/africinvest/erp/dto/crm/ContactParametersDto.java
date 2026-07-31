package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactParametersDto {

  private List<ParameterDto> types = new ArrayList<ParameterDto>();

  private List<ParameterDto> status = new ArrayList<ParameterDto>();

  private List<ParameterDto> importances = new ArrayList<ParameterDto>();

  private List<RegionDto> regions = new ArrayList<RegionDto>();

  private List<ParameterDto> linkedTo = new ArrayList<ParameterDto>();
  
  private List<ParameterDto> emailTypes = new ArrayList<>();

  private List<ParameterDto> phoneTypes = new ArrayList<>();

  private List<ParameterDto> addressTypes = new ArrayList<>();

  private List<ParameterDto> jobTitles = new ArrayList<>();

  private List<ParameterDto> nationalities = new ArrayList<>();

  private List<OfficeDto> offices = new ArrayList<>();


}
