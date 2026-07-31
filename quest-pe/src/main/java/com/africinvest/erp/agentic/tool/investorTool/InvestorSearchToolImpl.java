package com.africinvest.erp.agentic.tool.investorTool;

import com.africinvest.erp.agentic.model.investor.InvestorDetailsDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.investor.InvestorFilterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Parameter.ICountryService;
import com.africinvest.erp.service.Parameter.IParameterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvestorSearchToolImpl implements InvestorSearchTool {

    private final IInvestorService    investorService;
    private final ICommonService      commonService;
    private final InvestorMapper      investorMapper;
    private final ICountryService countryService ;
    private final IParameterService parameterService ;

    // ── LOOKUP TOOLS ─────────────────────────────────────────────────────────

    @Override
    public List<String> getAllInvestorNames() {
        log.info("[MODEL TOOL] getAllInvestorNames called");
        List<String> names = investorService.getAllInvestorNamesForModel();
        log.debug("[MODEL TOOL] {} investor names fetched", names.size());
        return names;
    }

    @Override
    public List<String> getAllCategories() {
        log.info("[MODEL TOOL] getAllCategories called");
        List<String> categories = parameterService.getInvestorParameters(ParameterTypeEnum.INVESTOR_CATEGORY) ;
        log.debug("[MODEL TOOL] {} categories fetched", categories.size());
        return categories;


    }

    @Override
    public List<String> getAllStatuses() {
        log.info("[MODEL TOOL] getAllStatuses called");
        List<String> statuses = Arrays.stream(InvestorStatusEnum.values())
                .map(Enum::name)
                .toList();
        log.debug("[MODEL TOOL] {} statuses fetched", statuses.size());
        return statuses;
    }

    @Override
    public List<String> getAllCountries() {
        log.info("[MODEL TOOL] getAllCountries called");
        List<String> allCountries = countryService.getAllActiveCountries() ;
        log.debug("[MODEL TOOL] {} countries fetched", allCountries.size());
        return allCountries;
    }

    // ── FILTER TOOL ──────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<InvestorDetailsDTO>> searchInvestors(
            @ToolParam(required = false) List<String> investorNames,
            @ToolParam(required = false) List<String> countries,
            @ToolParam(required = false) List<String> categories,
            @ToolParam(required = false) List<String> statuses) {

        ExplainableModelResponse<List<InvestorDetailsDTO>> response = new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] searchInvestors called — investorNames: {}, countries: {}, categories: {}, statuses: {}",
                investorNames, countries, categories, statuses);

        // guard: reject if nothing was provided
        if (commonService.isNullOrEmpty(investorNames) &&
                commonService.isNullOrEmpty(countries) &&
                commonService.isNullOrEmpty(categories) &&
                commonService.isNullOrEmpty(statuses)) {
            log.warn("[MODEL TOOL] searchInvestors called with no parameters — rejected");
            response.error(
                    "No filters were provided. Please specify at least one criterion such as investor name, country, category, or status.",
                    "verify user query, rectify parameters then recall searchInvestors");
            return response;
        }

        InvestorFilterDto filter = new InvestorFilterDto();

        // resolve investor names
        List<String> matchedInvestorNames = resolveInvestorNames(response, investorNames);
        if (matchedInvestorNames == null) return response;

        // resolve countries
        List<Long> countryIds = resolveCountries(response, countries);
        if (countryIds == null) return response;
        if (!countryIds.isEmpty()) {
            countryIds.forEach(id -> {
                LocationDto loc = new LocationDto();
                loc.setId(id);
                filter.getLocations().add(loc);
            });
        }

        // resolve categories
        List<ParameterDto> matchedCategories = resolveCategories(response, categories);
        if (matchedCategories == null) return response;
        filter.getCategories().addAll(matchedCategories);

        // resolve statuses
        List<InvestorStatusEnum> matchedStatuses = resolveStatuses(response, statuses);
        if (matchedStatuses == null) return response;
        filter.getStatus().addAll(matchedStatuses);

        // fetch and map
        List<InvestorDetailsDTO> results = investorService
                .getInvestorsForModel(
                        matchedInvestorNames.isEmpty() ? null : matchedInvestorNames,
                        filter)
                .stream()
                .map(investorMapper::investorToInvestorDetailsDTO)
                .toList();

        if (results.isEmpty()) {
            response.noResults("No investors found.", null);
            return response;
        }

        response.success(results, "Found : " + results.size() + " Investor(s).");
        log.info("[MODEL TOOL] searchInvestors returning {} results", results.size());
        return response;
    }

    // ── RESOLVERS ────────────────────────────────────────────────────────────

    /**
     * Resolves investor names using similarity search against all known investor names.
     */
    @Override
    public List<String> resolveInvestorNames(ExplainableModelResponse<?> response, List<String> investorNames) {
        if (commonService.isNullOrEmpty(investorNames)) return List.of();
        List<String> allNames = investorService.getAllInvestorNamesForModel();
        List<String> matchedNames = AgenticUtils.resolveMatchesWithSimilaritySearch(investorNames, allNames, null);

        if (matchedNames.isEmpty()) {
            response.error(
                    "No matching investor in the system for: " + investorNames,
                    "Existing investors are: " + allNames);
            return null;
        }
        response.appendExplanation(" Matched investors " + matchedNames +
                " based on input " + investorNames + ".");
        return matchedNames;
    }

    /**
     * Resolves country names using similarity search, then returns their IDs.
     */
    private List<Long> resolveCountries(ExplainableModelResponse<?> response, List<String> countries) {
        if (commonService.isNullOrEmpty(countries)) return List.of();

        List<String> allCountries = countryService.getAllActiveCountries() ;

        List<String> matchedCountries = AgenticUtils.resolveMatchesWithSimilaritySearch(
                countries, allCountries, null);

        if (matchedCountries.isEmpty()) {
            response.error(
                    "No matching country in the system for: " + countries,
                    "Existing countries are: " + allCountries);
            return null;
        }

        List<Long> countryIds = commonService.resolveCountryIds(response, matchedCountries);
        if (countryIds == null) return null;

        response.appendExplanation(" Matched countries " + matchedCountries +
                " based on input " + countries + ".");
        return countryIds;
    }

    /**
     * Resolves categories using similarity search against known parameter values.
     */
    private List<ParameterDto> resolveCategories(ExplainableModelResponse<?> response, List<String> categories) {
        if (commonService.isNullOrEmpty(categories)) return List.of();

        Map<String, ParameterDto> valueToParam = new HashMap<>();
        List<String> allCategoryValues = new ArrayList<>();

        parameterService.loadInvestorCategoryParameters(valueToParam, allCategoryValues);

        List<String> matchedValues = AgenticUtils.resolveMatchesWithSimilaritySearch(
                categories, allCategoryValues, null);

        if (matchedValues.isEmpty()) {
            response.error(
                    "No matching category in the system for: " + categories,
                    "Existing categories are: " + allCategoryValues);
            return null;
        }

        List<ParameterDto> resolvedParams = matchedValues.stream()
                .map(valueToParam::get)
                .toList();

        response.appendExplanation(" Matched categories " + matchedValues +
                " based on input " + categories + ".");
        return resolvedParams;
    }

    /**
     * Resolves statuses using similarity search against InvestorStatusEnum values.
     */
    private List<InvestorStatusEnum> resolveStatuses(ExplainableModelResponse<?> response, List<String> statuses) {
        if (commonService.isNullOrEmpty(statuses)) return List.of();

        List<String> allStatuses = Arrays.stream(InvestorStatusEnum.values())
                .map(Enum::name)
                .toList();

        List<String> matchedStatuses = AgenticUtils.resolveMatchesWithSimilaritySearch(
                statuses, allStatuses, null);

        if (matchedStatuses.isEmpty()) {
            response.error(
                    "No matching status in the system for: " + statuses,
                    "Existing statuses are: " + allStatuses);
            return null;
        }

        List<InvestorStatusEnum> resolved = matchedStatuses.stream()
                .map(InvestorStatusEnum::valueOf)
                .toList();

        response.appendExplanation(" Matched statuses " + matchedStatuses +
                " based on input " + statuses + ".");
        return resolved;
    }
}