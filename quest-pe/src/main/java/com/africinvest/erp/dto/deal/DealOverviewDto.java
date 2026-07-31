package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealOverviewDto {

  private ParameterDto operationType;
  private ParameterDto sourceType;
  private InvestmentEntityDto firstInvestmentEntity;
  private Double cashInAmount;
  private Double cashOutAmount;
  private Double debt;
  private Double equity;
  private double totalInvested;

  public DealOverviewDto() {

  }
}
