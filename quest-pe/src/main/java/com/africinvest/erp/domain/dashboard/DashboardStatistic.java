package com.africinvest.erp.domain.dashboard;

import java.util.Date;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DashboardStatistic {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date valuationDate;

  @Column
  private double paidIn;

  @Column
  private double distributed;

  @Column
  private double residualValue;

  @Column
  private double totalInvestedCapital;

  @Column
  private double realizedValue;

  @Column
  private double totalValue;

  @Column
  private double numberOfInvestments;

  @Column
  private double numberOfExits;

  @Column
  private double remainingInvestments;

  @Column
  private double grossMultiple;

  @Column
  private double grossMultipleOnExits;

  @Column
  private double grossIrr;

  @Column
  private double dpi;

  @Column
  private double rvpi;

  @Column
  private double tvpi;

  @Column
  private double totalFundsRaised;

  @Column
  private double totalAum;

  @Column
  private double dryPowder;

  @Column
  private double exitProceeds;

  @Column
  private double costUnrealized;

  @Column
  private double fmvUnrealized;

  @Column
  private double grossIrrOnExits;

  @Column
  private double netIrr;

  @Column
  private double costExited;
}
