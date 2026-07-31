package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.ArrayList;
import java.util.List;

import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingFilterDto {

  private List<AfricinvestEntityDto> fund;

  private List<ParameterDto> fundRaisingStatus;

  private List<ParameterDto> temperature;

  private List<AfricinvestEntityDto> investor;
  private List<InvestorVehicleDto> investorVehicle;

  public FundRaisingFilterDto() {
    this.fund = new ArrayList<>();
    this.fundRaisingStatus = new ArrayList<>();
    this.temperature = new ArrayList<>();
    this.investor = new ArrayList<>();
    this.investorVehicle=new ArrayList<>();
  }
}
