package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.dto.workflow.CustomWorkflowDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealSnapshotFilterParametersDto {

  private List<OfficeDto> offices;

  private List<OrderedParameterDto> dealTemperature;

  private List<FundNameDto> funds;

  private List<CustomWorkflowDto> customWorkflows;

  public DealSnapshotFilterParametersDto() {
    this.offices = new ArrayList<OfficeDto>();
    this.dealTemperature = new ArrayList<OrderedParameterDto>();
    this.funds = new ArrayList<FundNameDto>();
  }
}
