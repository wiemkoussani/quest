package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvestorCashflowScheduleFilter {

  private InvestorNameDto investor;
  private FundNameDto fund;
  private Long fromDate;
  private Long toDate;
  
}
