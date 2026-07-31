package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.FundPerformance;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundValuationWrapper {

  private Long id;

  private FundPerformance fundPerformance;

  private ValuationParametersDto valuationParameter;

}
