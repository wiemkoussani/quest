package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.dto.workflow.PipelineStatusGroupedByWorkflowDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealFilterParametersDto {

  private List<ParameterDto> africinvestSector;

  private List<RegionDto> countries;

  private List<OfficeDto> offices;

  private List<SectorDto> sectors;

  private List<OrderedParameterDto> dealTemperature;

  private List<PipelineStatusGroupedByWorkflowDto> pipelineStatusList;

  private List<ParameterDto> investmentRange;

  public DealFilterParametersDto() {
    this.africinvestSector = new ArrayList<ParameterDto>();
    this.countries = new ArrayList<RegionDto>();
    this.offices = new ArrayList<OfficeDto>();
    this.sectors = new ArrayList<SectorDto>();
    this.dealTemperature = new ArrayList<OrderedParameterDto>();
    this.pipelineStatusList = new ArrayList<>();
    this.investmentRange = new ArrayList<ParameterDto>();
  }
}
