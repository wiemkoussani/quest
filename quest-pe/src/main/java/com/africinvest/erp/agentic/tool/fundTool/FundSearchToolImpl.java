package com.africinvest.erp.agentic.tool.fundTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.fund.FundMiniModelDTO;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.fund.FundFilterCriteriaDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
@Transactional(readOnly = true)
public class FundSearchToolImpl implements IFundSearchTool{
    private final IFundService fundService;
    private final ICommonService commonService;
    private final FundMapper fundMapper;
    private final IParameterTypesService parameterTypesService;
    private final IParameterService parameterService;

    public FundSearchToolImpl(IFundService fundService, ICommonService commonService, FundMapper fundMapper, IParameterTypesService parameterTypesService, IParameterService parameterService) {
        this.fundService = fundService;
        this.commonService = commonService;
        this.fundMapper = fundMapper;
        this.parameterTypesService = parameterTypesService;
        this.parameterService = parameterService;
    }


    /**
     * Get list of funds accessible to the current user.
     * Only returns funds the user has permission to access.
     * Note: No sensitive IDs are exposed to the agent.
     */
    @Override
    public List<String> getFundNames() {
        log.info("[MODEL TOOL] getFundNames called");
        List<String> fundNames = fundService.getFundNamesForModel();
        log.debug("[MODEL TOOL] {} funds fetched", fundNames.size());
        return fundNames;
    }

    @Override
    public List<String> getAvailableFundTypes(){
        log.info("[MODEL TOOL] getAvailableFundTypes called");
        return parameterTypesService.getParameterByType(ParameterTypeEnum.FUND_TYPE).stream().map(Parameter::getValue).toList();
    }
    @Override
    public List<String> getAvailableFundStatuses(){
        log.info("[MODEL TOOL] getAvailableFundStatuses called");
        return parameterTypesService.getParameterByType(ParameterTypeEnum.FUND_STATUS).stream().map(Parameter::getValue).toList();
    }
    @Override
    public List<String> getAvailableFundCurrencies(){
        log.info("[MODEL TOOL] getAvailableFundCurrencies called");
        return parameterService.getCurrencies().stream().map(CurrencyDto::getName).toList();
    }

    @Override
    public List<String> getAvailableCountries() {
        log.info("[MODEL TOOL] getAvailableCountries called");
        return fundService.getAvailableCountries();
    }

    @Override
    public ExplainableModelResponse<List<FundMiniModelDTO>> filterFunds(
            List<String> fundNames,
            List<String> fundStatuses,
            List<String> fundTypes,
            List<String> currencies,
            List<String> countries) {
        log.info("[MODEL TOOL] filterFunds called");

        ExplainableModelResponse<List<FundMiniModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matchedFundNames = resolveFundNames(response, fundNames);
        if (matchedFundNames == null) return response;

        List<String> matchedFundStatuses = resolveFundStatuses(response, fundStatuses);
        if (matchedFundStatuses == null) return response;

        List<String> matchedFundTypes = resolveFundTypes(response, fundTypes);
        if (matchedFundTypes == null) return response;

        List<String> matchedFundCurrencies = resolveFundCurrencies(response, currencies);
        if (matchedFundCurrencies == null) return response;

        List<String> matchedCountries = resolveCountries(response, countries);
        if (matchedCountries == null) return response;

        FundFilterCriteriaDto filterCriteria = new FundFilterCriteriaDto();
        filterCriteria.setFundNames(matchedFundNames);
        filterCriteria.setFundStatuses(matchedFundStatuses);
        filterCriteria.setFundTypes(matchedFundTypes);
        filterCriteria.setCurrencies(matchedFundCurrencies);
        filterCriteria.setCountries(matchedCountries);


            if (!filterCriteria.hasAnyCriteria()) {
                log.warn("[MODEL TOOL] filterFunds called with no parameters — rejected");
                response.error(
                        "No filters were provided. Please specify at least one criterion such as fund name, status, type, currency, country, firstClosingDateFrom, firstClosingDateTo, fundTermDateFrom, fundTermDateTo, inceptionDateFrom, inceptionDateTo, minTargetAmount, maxTargetAmount.",
                        "verify user query, rectify parameters then recall filterFunds");
                return response;
            }

        List<Fund> matchingFunds = fundService.getFundForModel(filterCriteria);

        List<FundMiniModelDTO> funds = matchingFunds.stream()
                .map(fundMapper::fundToFundMiniModelDto)
                .toList();

        if (funds.isEmpty()) {
            response.noResults("No funds found.",null);
            return response;
        }

        response.success(funds,  " Found : " + funds.size() + " Funds.");
        log.info("filterFunds() returning {} results", funds.size());
        return response;
    }

    private List<String> resolveFundCurrencies(ExplainableModelResponse<List<FundMiniModelDTO>> response, List<String> currencies) {
        if(commonService.isNullOrEmpty(currencies)) return List.of();
        List<String> allCurrencies = getAvailableFundCurrencies();
        List<String> matchedCurrencies = AgenticUtils.resolveMatchesWithSimilaritySearch(currencies, allCurrencies, null);

        if (matchedCurrencies.isEmpty()){
            response.error("No matching currency in the system for :" + currencies,"Existing currencies are : " +  allCurrencies);
            return null;
        }
        response.appendExplanation(" Matched currencies " + matchedCurrencies +
                " based on input " + currencies+".");
        return matchedCurrencies;
    }

    private List<String> resolveFundTypes(ExplainableModelResponse<List<FundMiniModelDTO>> response, List<String> fundTypes) {
        if(commonService.isNullOrEmpty(fundTypes)) return List.of();
        List<String> allTypes = getAvailableFundTypes();
        List<String> matchedTypes = AgenticUtils.resolveMatchesWithSimilaritySearch(fundTypes, allTypes, null);

        if (matchedTypes.isEmpty()){
            response.error("No matching type in the system for :" + fundTypes,"Existing fund types are : " +  allTypes);
            return null;
        }
        response.appendExplanation(" Matched fund types " + matchedTypes +
                " based on input " + fundTypes+".");
        return matchedTypes;
    }

    private List<String> resolveFundStatuses(ExplainableModelResponse<List<FundMiniModelDTO>> response, List<String> fundStatuses) {
        if(commonService.isNullOrEmpty(fundStatuses)) return List.of();
        List<String> allStatuses = getAvailableFundStatuses();
        List<String> matchedStatuses = AgenticUtils.resolveMatchesWithSimilaritySearch(fundStatuses, allStatuses, null);

        if (matchedStatuses.isEmpty()){
            response.error("No matching status in the system for :" + fundStatuses,"Existing fund statuses are : " +  allStatuses);
            return null;
        }
        response.appendExplanation(" Matched fund statuses " + matchedStatuses +
                " based on input " + fundStatuses+".");
        return matchedStatuses;
    }

    private List<String> resolveCountries(ExplainableModelResponse<List<FundMiniModelDTO>> response, List<String> countries) {
        if(commonService.isNullOrEmpty(countries)) return List.of();
        List<String> allCountries = getAvailableCountries();
        List<String> matchedCountries = AgenticUtils.resolveMatchesWithSimilaritySearch(countries, allCountries, null);

        if (matchedCountries.isEmpty()){
            response.error("No matching country in the system for :" + countries,"Existing countries are : " +  allCountries);
            return null;
        }
        response.appendExplanation(" Matched countries " + matchedCountries +
                " based on input " + countries+".");
        return matchedCountries;
    }


    @Override
    public List<String> resolveFundNames(ExplainableModelResponse<?> response, List<String> names){
        if(commonService.isNullOrEmpty(names)) return List.of();
        List<String> allFunds = fundService.getFundNamesForModel();
        List<String> matchedFunds = AgenticUtils.resolveMatchesWithSimilaritySearch(names, allFunds, null);

        if (matchedFunds.isEmpty()){
            response.error("No matching fund in the system for :" + names,"Existing funds are : " +  allFunds);
            return null;
        }
        response.appendExplanation(" Matched funds " + matchedFunds +
                " based on input " + names+".");
        return matchedFunds;
    }
}
