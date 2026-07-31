package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.crm.ParameterDto;
import java.util.Date;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PortfolioPerformanceSimulationHistoryDto {

  private Long id;

  private DealNameDto deal;

  private Date calculationDate;

  private Date firstInvestmentDate;

  private Date lastDivestmentValoDate;

  private Date lastDivestmentDate;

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

  private double fmv;

  private Double grossIrr;

  private float held;

  private double investedInEquity;

  private double investedInDebt;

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
