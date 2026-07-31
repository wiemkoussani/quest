package com.africinvest.erp.dto.fund;

import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionShortcutDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CapitalCallAndDistDto {

  private double amount;

  private Long date;

  private String description;

  private FundNameDto fund;

  private Long id;

  private AfricinvestEntityDto investor;

  private InvestorCashflowTypeDto typeCashflow;

  private LoanPortionShortcutDto selectedLoanPortion;

  private LoanDto loan;

  private Long permissionLevel = 0L;

  private CurrencyDto currency;

  private double amountSecondary;

  private SubFundDto subFund;

  private FundShareholdingDto fundShareholding ;



}
