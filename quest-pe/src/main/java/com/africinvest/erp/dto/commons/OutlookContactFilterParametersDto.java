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
public class OutlookContactFilterParametersDto {

  private List<AfricinvestEntityDto> employedByList;

  private List<RegionDto> regionsAndCountries;

  private List<ParameterDto> types;

  private List<ParameterDto> jobTitles;
  private List<AfricinvestEntityDto> relatedTo;

  public OutlookContactFilterParametersDto() {
    this.employedByList = new ArrayList<AfricinvestEntityDto>();
    this.regionsAndCountries = new ArrayList<RegionDto>();
    this.types = new ArrayList<ParameterDto>();
    this.jobTitles = new ArrayList<ParameterDto>();
    this.relatedTo = new ArrayList<AfricinvestEntityDto>();
  }
}
