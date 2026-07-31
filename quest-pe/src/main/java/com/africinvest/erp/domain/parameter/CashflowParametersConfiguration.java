package com.africinvest.erp.domain.parameter;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

/**
 * Configuration linking a `CashflowFields` to an `InvestementCashflowType` (transaction nature).
 * <p>
 * Indicates if the field is mandatory or displayed for a given transaction type.
 */
@Entity
@Audited
@Getter
@Setter
public class CashflowParametersConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** Whether this field is mandatory for the transaction nature */
  @Column
  private boolean mandatory;

  /** Whether this field should be displayed for the transaction nature */
  @Column
  private boolean displayed;

  /** Associated transaction nature (investment cashflow type) */
  @ManyToOne(fetch = FetchType.LAZY)
  private InvestementCashflowType transactionNature;

  /** Associated cashflow field */
  @ManyToOne
  private CashflowFields associatedField;

  public CashflowParametersConfiguration() {
  }

  public CashflowParametersConfiguration(boolean mandatory, boolean displayed, InvestementCashflowType transactionNature, CashflowFields associatedField) {
    this.mandatory = mandatory;
    this.displayed = displayed;
    this.transactionNature = transactionNature;
    this.associatedField = associatedField;
  }
}
