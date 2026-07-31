package com.africinvest.erp.dto.commons;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OutlookContactParametersDto {

  private List<AfricinvestEntityDto> employedByList;
  private List<ParameterDto> emailTypes;
  private List<ParameterDto> phoneTypes;
  private List<ParameterDto> addressTypes;
  private List<RegionDto> regions = new ArrayList<RegionDto>();
  private List<ParameterDto> types;

  private List<ParameterDto> jobTitles = new ArrayList<>();


  public OutlookContactParametersDto() {
    this.employedByList = new ArrayList<AfricinvestEntityDto>();
    this.types = new ArrayList<ParameterDto>();
  }

}
