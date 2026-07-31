package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
public class FundShareholdingDto {

  private Date closingDate;

  private ParameterDto closingType;

  private double commitment;
  private double commitmentPortion;

  private FundNameDto fund;

  private Long id;

  private InvestorNameDto investor;

  private ShareholdingStats stats;

  private InvestorVehicleDto investorVehicle;

}
