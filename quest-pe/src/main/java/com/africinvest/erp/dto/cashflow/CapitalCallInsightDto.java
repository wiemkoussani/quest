package com.africinvest.erp.dto.cashflow;

import com.africinvest.erp.dto.investor.InvestorCashflowTypeDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanPortionShortcutDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CapitalCallInsightDto {

  List<CapitalCallAndDistGpt> capitalCallAndDistributionsGptList;
  FundDetails fundDetails;

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class CapitalCallAndDistGpt {

    private double amount;
    private Long date;
    private String description;
    private InvestorCashflowTypeDto typeCashflow;
    private LoanPortionShortcutDto selectedLoanPortion;
    private LoanDto loan;
  }

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
  public static class FundDetails {

    private String name;
    private String type;
    private String status;
    private String legalForm;
  }
}
