package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.enumerations.FinancialStatementTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComprehensiveIncomeStatementDto {

  private Long id;

  private Date issueDate;

  private FinancialStatementTypeEnum type;

  private FundNameDto fund;

  private Double otherNetChangesOfFinancialAssets;

  private Double realizedGainLoss;

  private Double transactionCost;

  private Double interestIncome;

  private Double dividendIncome;

  private Double equalisationIncome;

  private Double foreignExchangeDifference;

  private Double totalNetIncome;

  private Double investmentManagerFees;

  private Double administrationFees;

  private Double bankCharges;

  private Double custodianFees;

  private Double directorsFees;

  private Double investmentCommitteeFees;

  private Double professionalIndemnityFees;

  private Double legalAndProfessionalFees;

  private Double complianceAndRegulatoryFees;

  private Double otherExpenses;

  private Double totalOperatingExpenses;

  private Double dividendDistribution;

  private Double netMovementInNetAssets;

  public ComprehensiveIncomeStatementDto() {

  }
}
