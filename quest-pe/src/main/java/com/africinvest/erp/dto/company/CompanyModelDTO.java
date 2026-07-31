package com.africinvest.erp.dto.company;

import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Set;


/**
 * DTO representing the minimal information about a Company
 * required to generate core financial and company due diligence insights.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompanyModelDTO {

    // -----------------------
    // Basic Company Info
    // -----------------------

    /**
     * The name of the company.
     * Used to identify the target company in the due diligence report.
     */
    private String name;

    /**
     * The date when the company started its operations.
     * Helps assess operational history and maturity of the business.
     */
    private Date dateOfStartOfActivity;

    /**
     * The legal incorporation date of the company.
     * Used to verify legal existence and corporate history.
     */
    private Date incorporationDate;

    /**
     * A description of the company's business model and operations.
     * Useful to understand the core activities and sector context.
     */
    private String businessDescription;

    /**
     * The type of business model.
     * Provides insight into how the company generates revenue and operates.
     */
    private ParameterModelDTO businessModelType;

    // -----------------------
    // Financial Health (Core for Due Diligence)
    // -----------------------

    /**
     * Detailed financial records of the company.
     * Essential for quality of earnings (Q-of-E) analysis and historical trend evaluation.
     */
    private List<Financial> financials;

    /**
     * Total shareholder equity.
     * Used to assess financial stability and capital structure.
     */
    private Double equity;

    /**
     * Net income (profit or loss).
     * Key metric for profitability analysis and historical performance.
     */
    private Double netIncome;

    /**
     * Total revenue or turnover.
     * Core for evaluating company size, growth trends, and sales performance.
     */
    private Double turnover;

    /**
     * Total assets of the company.
     * Important for balance sheet evaluation and solvency analysis.
     */
    private Double totalAssets;

    /**
     * Net debt of the company.
     * Crucial to assess financial leverage and debt exposure.
     */
    private Double netDebt;

    // -----------------------
    // Governance / Ownership
    // -----------------------

    /**
     * Shareholders and their ownership stakes.
     * Used to analyze control, influence, and potential conflicts in governance.
     */
//    private Set<Shareholding> shareholdings;

    /**
     * Aggregated ownership statistics.
     * Provides a summarized view of ownership distribution.
     */
    private ShareholdingStatsModelDTO shareholdingStats;

    /**
     * Number of board seats.
     * Useful to understand governance structure and management oversight.
     */
    private Double numberOfBoardSeats;
}
