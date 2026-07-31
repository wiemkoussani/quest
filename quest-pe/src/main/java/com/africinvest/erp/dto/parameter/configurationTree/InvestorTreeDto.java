package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class InvestorTreeDto {

  private ArrayList<ParameterDto> vehicleType;

  private ArrayList<ParameterDto> investorCategory;

  private ArrayList<InvestorCashflowTypeDto> investorCashflowType;

  private ArrayList<ParameterDto> kycRisk;
}
