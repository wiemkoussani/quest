package com.africinvest.erp.dto.parameter;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestmentCashflowTypeFilterDto {

  private List<InvestementCashflowTypeDto> investmentCashflows;
}
