package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.InvestmentTypeDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DealTreeDto {

  private ArrayList<ParameterDto> dealRoleRelation;

  private ArrayList<ParameterDto> dealSubStatus;

  private ArrayList<ParameterDto> probabilityOfClosing;

  private ArrayList<ParameterDto> dealQuality;

  private ArrayList<InvestmentTypeDto> investmentType;


  private ArrayList<ParameterDto> investmentTypeEkuity;

  private ArrayList<ParameterDto> dealSourceType;

  private ArrayList<ICApprovalInstrumentTypeDto> icApprovalInstrumentType;

  private ArrayList<ParameterDto> operationType;

  private ArrayList<ParameterDto> stageAtEntry;

  private ArrayList<ParameterDto> africinvestSector;

  private ArrayList<ParameterDto> exit;

  private ArrayList<OrderedParameterDto> temperature;

  private ArrayList<ParameterDto> feesClassification;

  private ArrayList<ParameterDto> coInvestorInstrument;

  private ArrayList<ParameterDto> dealStakeholderRole;

  private ArrayList<ParameterDto> investmentRange;

  private ArrayList<ParameterDto> fundRole;

  private ArrayList<OrderedParameterDto> hotDeal;

  private ArrayList<ParameterDto> feesSubType;

}
