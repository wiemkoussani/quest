package com.africinvest.erp.dto;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CompanySummaryFilterDto {
  private List<LocationDto> countries;
  private List<OfficeDto> offices;
  private List<ParameterDto> typeList;
  private List<AfricinvestEntityDto> linkedTo;

  public CompanySummaryFilterDto() {
    this.countries = new ArrayList<>();
    this.offices = new ArrayList<>();
    this.typeList = new ArrayList<>();
    this.linkedTo = new ArrayList<>();
  }
}
