package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.fund.FundNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorCashflowScheduleParameters {

  private List<FundNameDto> funds;
  private List<InvestorNameDto> investors;

  public InvestorCashflowScheduleParameters() {
    this.funds = new ArrayList<>();
    this.investors = new ArrayList<>();
  }
}
