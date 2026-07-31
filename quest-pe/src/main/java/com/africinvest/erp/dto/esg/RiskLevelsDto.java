package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RiskLevelsDto {

  private ParameterDto environmentalRisk;

  private ParameterDto governanceRisk;

  private ParameterDto socialRisk;
}
