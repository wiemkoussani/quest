package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingInvestorDto {

  private String fundRaisingName;

  private FundNameDto fundName;

  private Long id;

  private InvestorVehicleDto vehicle;

  public String getFundRaisingName() {
    return fundRaisingName;
  }
}
