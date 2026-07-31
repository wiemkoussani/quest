package com.africinvest.erp.dto.loan;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.enumerations.LoanCategoryEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanConfigurationDto {

  private Long id;

  private ParameterDto receivableDefaultType;

  private ParameterDto payableDefaultType;

  private InvestementCashflowTypeDto investementCashflowType;

  private InvestorCashflowTypeDto investorCashflowType;

  private InvestementCashflowTypeDto valuationCashflowType;

  private LoanCategoryEnum loanCategory;

  public LoanConfigurationDto() {
  }
}
