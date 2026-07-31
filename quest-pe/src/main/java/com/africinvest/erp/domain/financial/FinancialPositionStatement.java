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
public class FinancialPositionStatement extends FinancialStatement {

  @Column
  private Double financialAssets;

  @Column
  private Double receivablesAndRepayments;

  @Column
  private Double cashAndCashEquivalents;

  @Column
  private Double capitalisationOfFormationExpenses;

  @Column
  private Double totalAssets;

  @Column
  private Double accruedExpenses;

  @Column
  private Double payables;

  @Column
  private Double totalLiabilities;

  @Column
  private Double netAssets;

  @Column
  private Boolean auditRelated = false;

  public FinancialPositionStatement() {
  }
}
