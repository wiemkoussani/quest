package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinancialStatementFilterDto {

  private List<FundNameDto> funds;

  public FinancialStatementFilterDto() {

  }
}
