package com.africinvest.erp.dto.userManagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleParametersDto {

  private List<OfficeDto> offices;

  private List<FundNameDto> funds;

  private List<RoleDto> staticRoles;

  private List<RoleDto> dynamicRoles;

  private List<DealNameDto> deals;

  private List<ParameterDto> positions;

  public RoleParametersDto() {
    this.offices = new ArrayList<OfficeDto>();
    this.funds = new ArrayList<FundNameDto>();
    this.deals = new ArrayList<DealNameDto>();
    this.positions = new ArrayList<ParameterDto>();
  }
}
