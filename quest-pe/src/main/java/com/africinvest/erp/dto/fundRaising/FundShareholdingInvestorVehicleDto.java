package com.africinvest.erp.dto.fundRaising;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Setter
@Getter
public class FundShareholdingInvestorVehicleDto {

  private Date closingDate;

  private ParameterDto closingType;

  private double commitment;

  private float commitmentPortion;

  private FundNameDto fund;

  private Long id;

  private AfricinvestEntityDto investorEntity;

  private ShareholdingStats stats;

  private FundShareholdingTypeEnum fundShareholdingType;

}
