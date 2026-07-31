package com.africinvest.erp.domain.notice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DrawdownDistributionCumulative {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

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

  @OneToOne
  private Drawdown drawdown;

  public DrawdownDistributionCumulative() {
  }
}
