package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class InvestorNameVehiclesDto {


  private Long id;
  private AfricinvestEntityDto investorEntity;

  private List<InvestorVehicleDto> investorVehicles;

  public InvestorNameVehiclesDto() {
    this.investorVehicles = new ArrayList<>();
  }
}
