package com.africinvest.erp.dto.impactData;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImpactDataIndicatorValueDto {

  protected Long id;
  private ImpactDataIndicatorDto indicator;
  private Double value;
}
