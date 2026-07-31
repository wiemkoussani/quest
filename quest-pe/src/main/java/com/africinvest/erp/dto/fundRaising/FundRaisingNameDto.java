package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingNameDto {

  private FundNameDto fund;

  private Long id;

  private InvestorNameDto investor;
}
