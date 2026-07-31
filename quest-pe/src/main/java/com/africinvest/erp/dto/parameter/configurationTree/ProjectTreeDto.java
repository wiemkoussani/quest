package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class ProjectTreeDto {

  private ArrayList<ParameterDto> natureOfInvestment;

  private ArrayList<ParameterDto> projectSector;

  private ArrayList<ParameterDto> activity;

  private ArrayList<OtherGovernorateDto> projectRegions;


}
