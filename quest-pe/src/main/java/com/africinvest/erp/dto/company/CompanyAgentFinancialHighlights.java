package com.africinvest.erp.dto.company;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Financial highlights for a company, including revenue, profitability, and balance sheet metrics.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAgentFinancialHighlights {
    private Double revenue;
    private Double turnover;
    private Double ebitda;
    private Double netIncome;
    private Double totalAssets;
    private Double netDebt;
    private Double equity;
    private Double netEquity;
    private Double numberOfBoardSeats;
}
