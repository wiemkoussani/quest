package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class PortfolioSimulationModelDTO {
    private double totalInvested;
    private double costOfExited;
    private double realizedProceeds;
    private double fmv;
    private float overallCostMultiple;
    private double overallCapitalGain;
}
