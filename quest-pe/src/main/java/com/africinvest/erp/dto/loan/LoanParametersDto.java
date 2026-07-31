package com.africinvest.erp.dto.loan;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.dto.spv.SPVNameDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class LoanParametersDto {

  private List<FundNameDto> funds;

  private List<SPVNameDto> spvs;

  private List<CurrencyDto> currencies;

  private List<ParameterDto> receivableTypes;

  private List<ParameterDto> payableTypes;

  private List<InvestorCashflowTypeDto> investorCashflowTypes;

  private List<InvestementCashflowTypeDto> investementCashflowTypes;

  public LoanParametersDto() {
    this.funds = new ArrayList<FundNameDto>();
    this.spvs = new ArrayList<SPVNameDto>();
    this.currencies = new ArrayList<>();
    this.investorCashflowTypes = new ArrayList<InvestorCashflowTypeDto>();
    this.investementCashflowTypes = new ArrayList<InvestementCashflowTypeDto>();
  }
}
