package com.africinvest.erp.agentic.tool.portfolioTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.function.Supplier;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortfolioSearchToolImpl implements IPortfolioSearchTool {

    private final IPortfolioService portfolioService;
    private final ICommonService    commonService;

    // ── LOOKUP TOOLS ─────────────────────────────────────────────────────────

    @Override
    public List<String> getAllPortfolioSectors() {
        log.info("[MODEL TOOL] getAllPortfolioSectors called");
        List<String> sectors = portfolioService.getAllPortfolioSectors();
        log.debug("[MODEL TOOL] {} sectors fetched", sectors.size());
        return sectors;
    }

    @Override
    public List<String> getAllPortfolioCountries() {
        log.info("[MODEL TOOL] getAllPortfolioCountries called");
        List<String> countries = portfolioService.getAllPortfolioCountries();
        log.debug("[MODEL TOOL] {} countries fetched", countries.size());
        return countries;
    }

    @Override
    public List<String> getAllPortfolioOffices() {
        log.info("[MODEL TOOL] getAllPortfolioOffices called");
        List<String> offices = portfolioService.getAllPortfolioOffices();
        log.debug("[MODEL TOOL] {} offices fetched", offices.size());
        return offices;
    }

    @Override
    public List<String> getAllPortfolioAfricinvestSectors() {
        log.info("[MODEL TOOL] getAllPortfolioAfricinvestSectors called");
        List<String> sectors = portfolioService.getAllPortfolioAfricinvestSectors();
        log.debug("[MODEL TOOL] {} africinvest sectors fetched", sectors.size());
        return sectors;
    }

    // ── FILTER TOOL ──────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<DealPortfolioWithPerformanceSimulationDto>> searchPortfolioDeals(
            @ToolParam(required = false) List<String> sectors,
            @ToolParam(required = false) List<String> countries,
            @ToolParam(required = false) List<String> offices,
            @ToolParam(required = false) List<String> africinvestSectors,
            @ToolParam(required = false) String startInvestDate,
            @ToolParam(required = false) String endInvestDate,
            @ToolParam(required = false) String startExitDate,
            @ToolParam(required = false) String endExitDate) {

        ExplainableModelResponse<List<DealPortfolioWithPerformanceSimulationDto>> response =
                new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] searchPortfolioDeals called — sectors: {}, countries: {}, offices: {}, " +
                        "africinvestSectors: {}, startInvestDate: {}, endInvestDate: {}, startExitDate: {}, endExitDate: {}",
                sectors, countries, offices, africinvestSectors,
                startInvestDate, endInvestDate, startExitDate, endExitDate);

        // guard: at least one filter required
        if (commonService.isNullOrEmpty(sectors)
                && commonService.isNullOrEmpty(countries)
                && commonService.isNullOrEmpty(offices)
                && commonService.isNullOrEmpty(africinvestSectors)
                && isBlank(startInvestDate) && isBlank(endInvestDate)
                && isBlank(startExitDate)   && isBlank(endExitDate)) {
            log.warn("[MODEL TOOL] searchPortfolioDeals called with no parameters — rejected");
            response.error(
                    "No filters were provided. Please specify at least one criterion such as sector, country, office, or date range.",
                    "Verify user query, rectify parameters then recall searchPortfolioDeals.");
            return response;
        }

        // resolve each filter via similarity search
        List<String> resolvedSectors = resolveLookup(response, sectors,
                portfolioService::getAllPortfolioSectors, "sector");
        if (resolvedSectors == null) return response;

        List<String> resolvedCountries = resolveLookup(response, countries,
                portfolioService::getAllPortfolioCountries, "country");
        if (resolvedCountries == null) return response;

        List<String> resolvedOffices = resolveLookup(response, offices,
                portfolioService::getAllPortfolioOffices, "office");
        if (resolvedOffices == null) return response;

        List<String> resolvedAfricinvestSectors = resolveLookup(response, africinvestSectors,
                portfolioService::getAllPortfolioAfricinvestSectors, "AfricInvest sector");
        if (resolvedAfricinvestSectors == null) return response;

        // build filter and fetch
        try {
            var filter = portfolioService.buildPortfolioFilter(
                    nullIfEmpty(resolvedSectors),
                    nullIfEmpty(resolvedCountries),
                    nullIfEmpty(resolvedOffices),
                    nullIfEmpty(resolvedAfricinvestSectors),
                    startInvestDate,
                    endInvestDate,
                    startExitDate,
                    endExitDate);

            if (filter == null) {
                response.noResults(
                        "No portfolio deals found matching the provided filters.",
                        "Try broadening the search criteria or check that the filter values exist.");
                return response;
            }

            List<DealPortfolioWithPerformanceSimulationDto> results =
                    portfolioService.findPortfolioByFilterWithMetrics(filter, 1, new Date());

            if (results == null || results.isEmpty()) {
                response.noResults(
                        "No portfolio deals found matching the provided filters.",
                        "Try broadening the search criteria.");
                return response;
            }

            response.success(results, "Found: " + results.size() + " portfolio deal(s).");
            log.info("[MODEL TOOL] searchPortfolioDeals returning {} results", results.size());

        } catch (Exception e) {
            log.error("[MODEL TOOL] searchPortfolioDeals failed", e);
            response.error(
                    "An error occurred while searching portfolio deals.",
                    "Retry searchPortfolioDeals or simplify the filters.");
        }

        return response;
    }

    // ── INTERNAL ─────────────────────────────────────────────────────────────

    @Override
    public List<String> resolveDealNames(ExplainableModelResponse<?> response, List<String> dealNames) {
        if (commonService.isNullOrEmpty(dealNames)) return List.of();

        List<String> allNames = portfolioService.getAllPortfolioDealNamesForModel();
        List<String> matched  = AgenticUtils.resolveMatchesWithSimilaritySearch(dealNames, allNames, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching portfolio deal in the system for: " + dealNames,
                    "Existing portfolio deals are: " + allNames);
            return null;
        }

        response.appendExplanation(" Matched deals " + matched + " based on input " + dealNames + ".");
        return matched;
    }

    // ── PRIVATE HELPERS ──────────────────────────────────────────────────────

    private List<String> resolveLookup(
            ExplainableModelResponse<?> response,
            List<String> input,
            Supplier<List<String>> allValuesSupplier,
            String label) {

        if (commonService.isNullOrEmpty(input)) return List.of();

        List<String> allValues = allValuesSupplier.get();
        List<String> matched   = AgenticUtils.resolveMatchesWithSimilaritySearch(input, allValues, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching " + label + " in the system for: " + input,
                    "Existing " + label + "s are: " + allValues);
            return null;
        }

        response.appendExplanation(" Matched " + label + "s " + matched + " based on input " + input + ".");
        return matched;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private <T> List<T> nullIfEmpty(List<T> list) {
        return (list == null || list.isEmpty()) ? null : list;
    }
}