package com.africinvest.erp.domain.deal;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DealPortfolioPerformanceHistory {

  @Id
  private Long id;


  private Long firstInvestmentDate;

  private Long lastDivestmentValoDate;

  private Long lastDivestmentDate;

  private Double investedInEquity;

  private Double investedInDebt;

  private Double investedInEquityCatalog;

  private Double investedInDebtCatalog;

  private Double investedInEquityHorsCatalog;

  private Double investedInDebtHorsCatalog;

  private Double investedInEquityFree;

  private Double investedInDebtFree;

  private Double totalInvested;

  private Double held;
  private Double divested;
  private Double costOfExited;
  private Double dividendsAndInterests;
  private Double realizedProceeds;
  private Double capitalGain;
  private Double costMultiple;
  private Double grossIrr;

  private Double costOfUnrealized;
  private Double unrealizedDividendsAndInterests;
  private Double fmv;
  private Double unrealizedCapitalGain;
  private Double unrealizedCostMultiple;
  private Double unrealizedGrossIrr;

  private Double overallCapitalGain;
  private Double overallCostMultiple;
  private Double overallGrossIrr;
  @ManyToOne
  private Deal deal;

}
