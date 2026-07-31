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
public class ChangesInNetAssetsStatement extends FinancialStatement {

  @Column
  private Double netAssetsAttributableToHolders;

  @Column
  private Double proceedsFromRedeemableSharesIssued;

  @Column
  private Double redemptionOfRedeemableShares;

  @Column
  private Double netIncreaseFromShareTransactions;

  @Column
  private Double gainOrLossForPeriod;

  @Column
  private Double adjustmentAfterCapitalizedFormationExpenses;

  @Column
  private Double netIncreaseOrDecreaseInNetAssets;

  @Column
  private Double netAssetsAttributableToPartners;

  public ChangesInNetAssetsStatement() {
  }
}
