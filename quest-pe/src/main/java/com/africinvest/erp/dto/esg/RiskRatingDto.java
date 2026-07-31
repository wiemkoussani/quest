package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RiskRatingDto {

  private ParameterDto currExitLevel;

  private ParameterDto entryLevel;

  private Long id;

  private String name;

  private ParameterDto riskType;

}
