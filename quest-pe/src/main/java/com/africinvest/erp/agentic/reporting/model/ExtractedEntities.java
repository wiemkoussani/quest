package com.africinvest.erp.agentic.reporting.model;

import java.io.Serializable;
import java.util.List;

public record ExtractedEntities(
        String intent,
        String reply,
        List<String> funds,
        List<String> deals,
        List<String> companies,
        List<String> regions,
        List<String> sectors,
        List<String> investors,
        List<String> committees,
        String timeframe,
        String reportType
) implements Serializable {

    public static final String INTENT_REPORT       = "REPORT";
    public static final String INTENT_CHITCHAT     = "CHITCHAT";
    public static final String INTENT_OUT_OF_SCOPE = "OUT_OF_SCOPE";

    public boolean isReport() {
        return intent == null || INTENT_REPORT.equalsIgnoreCase(intent);
    }

    /** Returns a copy with the companies list replaced (used to inject a deterministically-recovered company). */
    public ExtractedEntities withCompanies(List<String> newCompanies) {
        return new ExtractedEntities(intent, reply, funds, deals, newCompanies, regions, sectors,
                investors, committees, timeframe, reportType);
    }

    /** Returns a copy with the funds list replaced (used to inject a deterministically-recovered fund). */
    public ExtractedEntities withFunds(List<String> newFunds) {
        return new ExtractedEntities(intent, reply, newFunds, deals, companies, regions, sectors,
                investors, committees, timeframe, reportType);
    }

    /** Returns a copy with the deals list replaced (deterministically-recovered deal). */
    public ExtractedEntities withDeals(List<String> newDeals) {
        return new ExtractedEntities(intent, reply, funds, newDeals, companies, regions, sectors,
                investors, committees, timeframe, reportType);
    }

    /** Returns a copy with the investors list replaced (deterministically-recovered investor). */
    public ExtractedEntities withInvestors(List<String> newInvestors) {
        return new ExtractedEntities(intent, reply, funds, deals, companies, regions, sectors,
                newInvestors, committees, timeframe, reportType);
    }

    public boolean isEmpty() {
        return safe(funds).isEmpty()
                && safe(deals).isEmpty()
                && safe(companies).isEmpty()
                && safe(regions).isEmpty()
                && safe(sectors).isEmpty()
                && safe(investors).isEmpty()
                && safe(committees).isEmpty()
                && (timeframe == null || timeframe.isBlank());
    }

    private static List<String> safe(List<String> list) {
        return list == null ? List.of() : list;
    }
}
