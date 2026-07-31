package com.africinvest.erp.dto.receivable;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReceivableTypeParamDto {

  private ParameterDto type;

  private InvestementCashflowTypeDto correspondantCashflowType;

  private InvestorCashflowTypeDto correspondantInvestorCashflowType;

  public ReceivableTypeParamDto() {

  }
}
