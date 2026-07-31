package com.africinvest.erp.agentic.model.portfolio;

import com.africinvest.erp.agentic.model.deal.ImpactDataModelDTO;
import com.africinvest.erp.dto.financial.FinancialDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Combined deal metrics DTO covering:
 * - financials: Compte de résultat (revenue, EBITDA, grossMargin, netIncome) + Bilan (Actif/Passif)
 * - esgKeyFigures: Key ESG Figures (employee counts, jobs, women, etc.)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DealPortfolioKeyMetricsDto {
    private List<FinancialDto> financials;
    private List<ImpactDataModelDTO> esgKeyFigures;
}
