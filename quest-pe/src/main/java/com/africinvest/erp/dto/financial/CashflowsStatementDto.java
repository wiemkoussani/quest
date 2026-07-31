package com.africinvest.erp.dto.financial;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.enumerations.FinancialStatementTypeEnum;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CashflowsStatementDto {

  private Long id;

  private Date issueDate;

  private FinancialStatementTypeEnum type;

  private FundNameDto fund;

  private Double bankInterest;

  private Double otherInterest;

  private Double paymentsOnRedemptionOfRedeemableShares;

  private Double dividendsReceived;

  private Double dividendsPaid;

  private Double paymentsToServiceProviders;

  private Double purchaseOfInvestments;

  private Double proceedsFromSaleOfInvestments;

  private Double netCashInOperatingActivities;

  private Double amountReceivedOnCreationOfRedeemableShares;

  private Double netCashFromFinancingActivities;

  private Double movementsInCashAndCashEquivalents;

  private Double cashAndCashEqAtBoP;

  private Double cashAndCashEqAtEoP;

  public CashflowsStatementDto() {

  }
}
