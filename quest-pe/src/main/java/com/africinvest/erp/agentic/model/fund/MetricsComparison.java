package com.africinvest.erp.agentic.model.fund;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Nested class for metrics comparison
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
public class MetricsComparison {
    private String fund1Name;
    private String fund2Name;

    // Portfolio size
    private Integer fund1CompaniesNumber;
    private Integer fund2CompaniesNumber;

    // Exits
    private Integer fund1ExitedNumber;
    private Integer fund2ExitedNumber;

    // Investment amounts
    private Double fund1TotalInvested;
    private Double fund2TotalInvested;

    // Average ticket size
    private Double fund1InvestmentTicket;
    private Double fund2InvestmentTicket;

    // Committed capital
    private Double fund1CommittedCapital;
    private Double fund2CommittedCapital;

    // Differences and ratios
    private Integer companiesNumberDifference;
    private Double companiesNumberRatio; // Fund1/Fund2

    private Integer exitedNumberDifference;
    private Double exitedNumberRatio; // Fund1/Fund2

    private Double totalInvestedDifference;
    private Double totalInvestedRatio; // Fund1/Fund2

    private Double investmentTicketDifference;
    private Double investmentTicketRatio; // Fund1/Fund2

    private Double committedCapitalDifference;
    private Double committedCapitalRatio; // Fund1/Fund2
}
