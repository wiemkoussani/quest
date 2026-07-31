package com.africinvest.erp.dto.impactData;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactAccidentsDto {

  protected Long id;
  private AccidentIndicatorDto indicator;
  private String comment;
  private Long numberOfAccident;
}
