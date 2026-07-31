package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.grantmanagement.BenefitNameTypeDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class GrantTreeDto {

  private ArrayList<BenefitNameTypeDto> benefitName;

  private ArrayList<ParameterDto> regionalDevelopmentGrantType;
  private ArrayList<ParameterDto> economicPerformanceGrantType;
  private ArrayList<ParameterDto> economicPerformanceGrantCategory;
  private ArrayList<ParameterDto> economicPerformanceGrantCompanyType;
  private ArrayList<ParameterDto> prioritySectorsGrantCategory;
  private ArrayList<ParameterDto> economicSectorsGrantCategory;
  private ArrayList<ParameterDto> nationalInterestProjectGrantCategory;
  private ArrayList<ParameterDto> sustainableDevelopmentGrantCategory;

}
