package com.africinvest.erp.agentic.model.investor;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class DealPortfolioModelDTO {
    private String companyName;
    private String dealStatus;
    private String localCurrency;
    private String foreignCurrency;
    private String investmentType;
    private PortfolioSimulationModelDTO portfolioSimulation;
}
