package com.africinvest.erp.domain.financial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CashflowsStatement extends FinancialStatement {

  @Column
  private Double bankInterest;

  @Column
  private Double otherInterest;
  @Column
  private Double paymentsOnRedemptionOfRedeemableShares;
  @Column
  private Double dividendsReceived;

  @Column
  private Double dividendsPaid;

  @Column
  private Double paymentsToServiceProviders;

  @Column
  private Double purchaseOfInvestments;

  @Column
  private Double proceedsFromSaleOfInvestments;

  @Column
  private Double netCashInOperatingActivities;

  @Column
  private Double amountReceivedOnCreationOfRedeemableShares;

  @Column
  private Double netCashFromFinancingActivities;

  @Column
  private Double movementsInCashAndCashEquivalents;

  @Column
  private Double cashAndCashEqAtBoP;

  @Column
  private Double cashAndCashEqAtEoP;

  public CashflowsStatement() {
  }
}
