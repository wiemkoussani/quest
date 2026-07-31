package com.africinvest.erp.domain.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PortfolioPerformanceSimulation {

  private double costOfExited;

  private double costOfExitedDebt;

  private double costOfUnrealized;

  private double capitalGain;

  private float costMultiple;

  private double costOfExitedEquity;

  private float divestedPartDebt;

  private float divested;

  private double dividendsAndInterests;

  private float divestedPartEquity;

  private Long firstInvestmentDate;

  private double fmv;

  private CurrencyDto fundCurrency;

  private Double grossIrr;

  private float held;

  private double investedInEquity;

  private double investedInDebt;

  private double investedInEquityCatalog;

  private double investedInDebtCatalog;

  private double investedInEquityHorsCatalog;

  private double investedInDebtHorsCatalog;

  private double investedInEquityFree;

  private double investedInDebtFree;

  private Long lastDivestmentValoDate;

  private Long lastDivestmentDate;

  // private float notDivestedPartDebt;

  // private float notDivestedPartEquity;

  private double overallCost;

  private double overallCapitalGain;

  private Double overallGrossIrr;

  private float overallCostMultiple;

  private double realizedProceeds;

  private double totalInvested;

  private double unrealizedDividendsAndInterests;

  private double unrealizedCapitalGain;

  private float unrealizedCostMultiple;

  private Double unrealizedGrossIrr;

  private ParameterDto valuationMethod;
}
