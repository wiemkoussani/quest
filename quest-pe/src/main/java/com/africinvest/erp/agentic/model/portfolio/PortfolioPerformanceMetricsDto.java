package com.africinvest.erp.agentic.model.portfolio;

import lombok.Getter;
import lombok.Setter;

/**
 * Portfolio Performance Metrics DTO with exactly the 16 fields needed for performance reporting.
 * Maps directly from PortfolioPerformanceSimulation.
 */
@Getter
@Setter
public class PortfolioPerformanceMetricsDto {
    
    // Realized Metrics
    private Double realCost;                 // costOfExited
    private Double divIntRealized;           // dividendsAndInterests
    private Double exProc;                   // realizedProceeds
    private Double gainLossRealized;         // capitalGain
    private Double momRealized;              // costMultiple
    private Double irrRealized;              // grossIrr
    
    // Unrealized Metrics
    private Double unrealCost;               // costOfUnrealized
    private Double divIntUnrealized;         // unrealizedDividendsAndInterests
    private Double fmv;                      // fmv
    private Double gainLossUnrealized;       // unrealizedCapitalGain
    private Double momUnrealized;            // unrealizedCostMultiple
    private Double irrUnrealized;            // unrealizedGrossIrr
    
    // Valuation & Overall
    private String valuationMethod;          // valuationMethod.description
    private Double gainLossOverall;          // overallCapitalGain
    private Double momOverall;               // overallCostMultiple
    private Double irrOverall;               // overallGrossIrr
}
