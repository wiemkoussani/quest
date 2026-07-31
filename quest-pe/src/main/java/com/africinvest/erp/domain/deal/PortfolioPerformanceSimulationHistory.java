package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.parameter.Parameter;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class PortfolioPerformanceSimulationHistory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private PortfolioHistory portfolioHistory;

  @Column
  private Date calculationDate;

  @Column
  private Date firstInvestmentDate;

  @Column
  private Date lastDivestmentValoDate;

  @Column
  private Date lastDivestmentDate;

  @Column
  private double costOfExited;

  @Column
  private double costOfExitedDebt;

  @Column
  private double costOfUnrealized;

  @Column
  private double capitalGain;

  @Column
  private float costMultiple;

  @Column
  private double costOfExitedEquity;

  @Column
  private float divestedPartDebt;

  @Column
  private float divested;

  @Column
  private double dividendsAndInterests;

  @Column
  private float divestedPartEquity;

  @Column
  private double fmv;

  @Column
  private Double grossIrr;

  @Column
  private float held;

  @Column
  private double investedInEquity;

  @Column
  private double investedInDebt;

  @Column
  private double overallCost;

  @Column
  private double overallCapitalGain;

  @Column
  private Double overallGrossIrr;

  @Column
  private float overallCostMultiple;

  @Column
  private double realizedProceeds;

  @Column
  private double totalInvested;

  @Column
  private double unrealizedDividendsAndInterests;

  @Column
  private double unrealizedCapitalGain;

  @Column
  private float unrealizedCostMultiple;

  @Column
  private Double unrealizedGrossIrr;

  @ManyToOne
  private Parameter valuationMethod;


}
