package com.africinvest.erp.dto.fund;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ValuationParametersDto {

  private Long calculationDate;

  private Double netIrrAfterCarried;

  private Double otherAssets;

  private Double otherLiabilities;
}
