package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.deal.FicheESGModelDTO;
import com.africinvest.erp.agentic.model.portfolio.PortfolioLoanSlimDto;
import com.africinvest.erp.agentic.model.portfolio.PortfolioPerformanceMetricsDto;
import com.africinvest.erp.agentic.model.portfolio.PortfolioPositionSlimDto;
import com.africinvest.erp.agentic.model.portfolio.PortfolioTransactionSlimDto;
import com.africinvest.erp.dto.deal.DealMetrics;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public final class FinancialContextBuilder {

    private FinancialContextBuilder() {}

    public static String buildContext(
            String dealName,
            List<PortfolioPerformanceMetricsDto> kpis,
            PortfolioPositionSlimDto position,
            List<PortfolioLoanSlimDto> loans,
            List<PortfolioTransactionSlimDto> transactions,
            List<PortfolioTransactionSlimDto> valuations,
            DealMetrics finMetrics,
            DealMetrics opMetrics,
            DealMetrics riskMetrics,
            FicheESGModelDTO esg,
            List<ESGActionPlanDto> vcp,
            String currency) {

        StringBuilder sb = new StringBuilder();
        sb.append("=== PORTFOLIO DATA ===\n\n");

        boolean hasAny = false;

        // ── KPIs ──
        if (kpis != null && !kpis.isEmpty()) {
            hasAny = true;
            var kpi = kpis.get(0);
            sb.append("RETURN METRICS\n");
            sb.append("  IRR (overall):       ").append(formatPct(kpi.getIrrOverall())).append("\n");
            sb.append("  MoM (overall):       ").append(formatX(kpi.getMomOverall())).append("\n");
            sb.append("  IRR (realized):      ").append(formatPct(kpi.getIrrRealized())).append("\n");
            sb.append("  MoM (realized):      ").append(formatX(kpi.getMomRealized())).append("\n");
            sb.append("  Realized gain:       ").append(formatUsd(kpi.getGainLossRealized(), currency)).append("\n");
            sb.append("  Unrealized gain:     ").append(formatUsd(kpi.getGainLossUnrealized(), currency)).append("\n");
            sb.append("  FMV:                 ").append(formatUsd(kpi.getFmv(), currency)).append("\n\n");
        }

        // ── Position ──
        if (position != null) {
            hasAny = true;
            sb.append("POSITION\n");
            sb.append("  Total subscribed:    ").append(formatUsd(position.getTotalValueOfSharesSubscribed(), currency)).append("\n");
            sb.append("  Total paid:          ").append(formatUsd(position.getTotalValueOfSharesPaid(), currency)).append("\n");
            sb.append("  Outstanding held:    ").append(formatUsd(position.getOutstandingTotalValueOfSharesHeldAtCost(), currency)).append("\n");
            sb.append("  Total revenues due:  ").append(formatUsd(position.getTotalRevenuesDue(), currency)).append("\n");
            sb.append("  Total revenues recv: ").append(formatUsd(position.getTotalRevenuesPerceived(), currency)).append("\n\n");
        }

        // ── Transactions ──
        if (transactions != null && !transactions.isEmpty()) {
            hasAny = true;
            sb.append("TRANSACTIONS\n");
            for (var t : transactions) {
                sb.append("  ").append(safeStr(t.getTransactionType()))
                        .append(" (").append(safeStr(t.getTransactionNature())).append(")")
                        .append(": ").append(formatUsd(t.getAmountInFcy(), currency))
                        .append(" ").append(safeStr(t.getCurrency()))
                        .append(" — ").append(safeStr(t.getCompany()))
                        .append(" (").append(formatDate(t.getDate())).append(")");
                if (t.getDescription() != null && !t.getDescription().isBlank()) {
                    sb.append(" — ").append(t.getDescription());
                }
                sb.append("\n");
            }
            sb.append("\n");
        }

        // ── Loans ──
        if (loans != null && !loans.isEmpty()) {
            hasAny = true;
            sb.append("LEVERAGE\n");
            double totalLoanAmt = loans.stream().mapToDouble(l -> l.getAmount() != null ? l.getAmount() : 0.0).sum();
            sb.append("  Total loans:         ").append(formatUsd(totalLoanAmt, currency)).append("\n");
            sb.append("  Loan count:          ").append(loans.size()).append("\n");
            for (var l : loans) {
                sb.append("    - ").append(safeStr(l.getLoanName()))
                        .append(": ").append(formatUsd(l.getAmount(), currency))
                        .append(" (").append(safeStr(l.getType()))
                        .append(l.getRatePercentage() != null ? ", " + formatPct(l.getRatePercentage() / 100) : "")
                        .append(l.getInterests() != null ? ", interests=" + formatUsd(l.getInterests(), currency) : "")
                        .append(")\n");
            }
            sb.append("\n");
        }

        // ── Valuations ──
        if (valuations != null && !valuations.isEmpty()) {
            hasAny = true;
            sb.append("VALUATIONS\n");
            for (var v : valuations) {
                sb.append("  ").append(safeStr(v.getTransactionType()))
                        .append(": ").append(formatUsd(v.getAmountInFcy(), currency))
                        .append(" (").append(formatDate(v.getDate())).append(")\n");
            }
            sb.append("\n");
        }

        // ── Deal metrics ──
        hasAny |= appendMetrics(sb, "FINANCIAL METRICS", finMetrics);
        hasAny |= appendMetrics(sb, "OPERATING METRICS", opMetrics);
        hasAny |= appendMetrics(sb, "RISK METRICS", riskMetrics);

        // ── ESG ──
        if (esg != null) {
            hasAny = true;
            sb.append("ESG\n");
            sb.append("  Scoring at entry:    ").append(safeStr(esg.getScoringAtEntry())).append("\n");
            sb.append("  Current scoring:     ").append(safeStr(esg.getCurrentScoring())).append("\n");
            sb.append("  Grade at entry:      ").append(safeStr(esg.getGradeAtEntry())).append("\n");
            sb.append("  Current grade:       ").append(safeStr(esg.getCurrentGrade())).append("\n");
            sb.append("  E/S/G risk:          ").append(safeStr(esg.getEnvironmentalRisk()))
                    .append(" / ").append(safeStr(esg.getSocialRisk()))
                    .append(" / ").append(safeStr(esg.getGovernanceRisk())).append("\n\n");
        }

        // ── VCP ──
        if (vcp != null && !vcp.isEmpty()) {
            hasAny = true;
            long total = vcp.size();
            long atRisk = vcp.stream()
                    .filter(a -> "AT_RISK".equals(a.getPlannedCompletionDateState()))
                    .count();
            long completed = vcp.stream()
                    .filter(a -> a.getRealEndDate() != null)
                    .count();
            sb.append("VALUE CREATION PLAN\n");
            sb.append("  Total actions:       ").append(total).append("\n");
            sb.append("  Completed:           ").append(completed).append("\n");
            sb.append("  At risk:             ").append(atRisk).append("\n\n");
        }

        if (!hasAny) {
            sb.append("(no financial monitoring data recorded)\n");
        }

        sb.append("=== END PORTFOLIO DATA ===");
        return sb.toString().trim();
    }

    private static boolean appendMetrics(StringBuilder sb, String heading, DealMetrics metrics) {
        if (metrics == null || metrics.getExcelLikeData() == null || metrics.getExcelLikeData().isEmpty()) {
            return false;
        }
        sb.append(heading).append("\n");

        for (Map.Entry<String, List<MetricValueDto>> entry : metrics.getExcelLikeData().entrySet()) {
            String identifier = entry.getKey();
            for (MetricValueDto mv : entry.getValue()) {
                if (mv.getValue() != null && mv.getLabel() != null) {
                    sb.append("  ").append(mv.getLabel())
                            .append(" [").append(identifier).append("]: ")
                            .append(mv.getValue()).append("\n");
                }
            }
        }

        sb.append("\n");
        return true;
    }

    private static String formatPct(Double v) {
        if (v == null) return "\u2014";
        return String.format("%.1f%%", v * 100);
    }

    private static String formatX(Double v) {
        if (v == null) return "\u2014";
        return String.format("%.2fx", v);
    }

    private static String formatUsd(Double v, String currency) {
        if (v == null) return "\u2014";
        if (currency == null || "USD".equalsIgnoreCase(currency)) {
            return String.format("$%,.0f", v);
        }
        return String.format("%,.0f %s", v, currency);
    }

    private static String safeStr(String v) {
        return v != null ? v : "";
    }

    private static String formatDate(Date d) {
        if (d == null) return "";
        return new SimpleDateFormat("dd/MM/yyyy").format(d);
    }
}
