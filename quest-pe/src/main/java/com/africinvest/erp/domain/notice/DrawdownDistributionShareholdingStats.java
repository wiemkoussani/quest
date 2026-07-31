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
public class DrawdownDistributionShareholdingStats {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Double sharesIssued;

  @Column
  private Double numberOfShares;

  @Column
  private Double percentage;

  @Column
  private Double shareValuePerUnit;

  @OneToOne
  private Drawdown drawdown;

  public DrawdownDistributionShareholdingStats() {
  }
}
