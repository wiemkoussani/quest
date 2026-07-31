package com.africinvest.erp.dto.grantmanagement;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.DelegationDto;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProjectParameterDto {
  private List<ParameterDto> sectors;
  private List<ParameterDto> activities;
  private List<ParameterDto> natureOfInvestments;
  private List<OtherGovernorateDto> governorates;
  private List<DelegationDto> delegations;
}
