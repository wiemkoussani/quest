package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.investor.InvestorVehicleNameDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingSnapshotDto {

  private Long id;

  private FundNameDto fundName;

  private InvestorNameDto investor;

  private InvestorVehicleNameDto investorVehicle;

  private Double amount;

  private ParameterDto fundRaisingStatus;

  private Double low;

  private Double high;

  public FundRaisingSnapshotDto() {
  }
}
