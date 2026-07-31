package com.africinvest.erp.domain.notice;

import com.africinvest.erp.domain.investor.Investor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DrawdownDistributionStats {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Double unfundedCommitment;

  @Column
  private Double netCapitalContribution;

  @Column
  private Double cumulativeContribution;

  @Column
  private Double cumulativeDistribution;

  @Column
  private Double recallable;

  @Column
  private Double nonRecallable;

  @Column
  private Double dividends;

  @Column
  private Double numberOfShares;

  @Column
  private Double sharesIssued;

  @Column
  private Double percentageShareholding;

  @Column
  private Double shareValuePerUnit;

  @ManyToOne
  private Drawdown drawdown;

  @ManyToOne
  private Investor investor;

  @Column
  private Double cumulativeIssuedNbOfShares;

  @Column
  private Double cumulativeRedeemedNbOfShares;

  @Column
  private Double cumulativeDrawdownContribution;

  @Column
  private Double cumulativeRecallableDistribution;

  @Column
  private Double cumulativeNonRecallableDistribution;

  @Column
  private Double cumulativeDividendsDistribution;

  public DrawdownDistributionStats() {
  }
}
