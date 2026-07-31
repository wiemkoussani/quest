package com.africinvest.erp.agentic.tool.dealTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.deal.DealMiniModelDTO;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.deal.DealFilterDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.Company.ICompanySummaryService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Parameter.IDealParameterService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.views.CompanyView;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DealSearchToolImpl implements IDealSearchTool {
    private final IDealService dealService ;
    private final ICommonService commonService;
    private final IParameterTypesService parameterTypesService;
    private final ParameterMapper parameterMapper;
    private final IDealParameterService dealParameterService;
    private final ICompanySummaryService companySummaryService;
    private final IFundService fundService;
    private final DealMapper dealMapper;
    private final IParameterService parameterService;

    /**
     *
     * @return all the available deal names
     */
    @Override
    public List<String> getAllDealNames() {
        log.info("[MODEL TOOL] getAllDealNames called");
        List<String> dealNames = dealService.getDealNamesForModel(null);
        log.debug("[MODEL TOOL] {} deals fetched", dealNames.size());
        return dealNames;

    }

    /**
     *
     * @return all the available active deal names
     */
    @Override
    public List<String> getAllActiveDealNames() {
        log.info("[MODEL TOOL] getActiveDealNames called");
        List<String> dealNames =  dealService.getDealNamesForModel("active");
        log.debug("[MODEL TOOL] {} active deals fetched", dealNames.size());
        return dealNames;

    }
    /**
     *
     * @return all the available dead deal names
     */
    @Override
    public List<String> getAllDeadDealNames() {
        log.info("[MODEL TOOL] getAllDeadDealNames called");
        List<String> dealNames =  dealService.getDealNamesForModel("dead");
        log.debug("[MODEL TOOL] {} dead deals fetched", dealNames.size());
        return dealNames;

    }
    // lookups tools
    /**
     *
     * @return all the available sectors for deal
     */
    @Override
    public List<String> getAllSectors() {
        log.info("[MODEL TOOL] getAllSectors called");
        List<String> sectors = parameterService.getSectors()
                .stream()
                .map(SectorDto::getName)
                .filter(name -> name != null && !name.isBlank())
                .toList();
        log.debug("[MODEL TOOL] {} Sectors fetched", sectors.size());
        return sectors;
    }

    /**
     *
     * @return all the available funds
     */
    @Override
    public List<String> getAllFunds() {
        log.info("[MODEL TOOL] getAllFunds called");
        List<String> funds = fundService.getAllAccessibleFunds()
                .stream()
                .map(f -> f.getName() != null ? f.getName() : f.getShortName())
                .filter(name -> name != null && !name.isBlank())
                .toList();
        log.debug("[MODEL TOOL] {} Funds fetched", funds.size());
        return funds;
    }

    /**
     *
     * @return all the available deal statuses
     */
    @Override
    public List<String> getAllStatuses() {
        log.info("[MODEL TOOL] getAllStatuses called");
        List<String> statuses = dealService.getDealStatus();
        log.debug("[MODEL TOOL] {} Deal statuses fetched", statuses.size());
        return statuses;
    }

    /**
     *
     * @return all the available deal types
     */
    @Override
    public List<ParameterModelDTO> getAllDealInvestmentTypes() {
        log.info("[MODEL TOOL] getAllInvestmentTypes called");
        List<ParameterModelDTO> types = parameterTypesService
                .getParameterByType(ParameterTypeEnum.INVESTMENT_TYPE)
                .stream()
                .map(parameterMapper::parameterToParameterModelDTO)
                .toList();
        log.debug("[MODEL TOOL] {} Deal types fetched", types.size());
        return types;
    }

    /**
     *
     * @return all the available companies
     */
    @Override
    public List<String> getAllCompanies() {
        log.info("[MODEL TOOL] getAllCompanies called");
        List<String> allCompanies = companySummaryService.getAllAccessibleCompanies().stream().map(CompanyView::getName).toList();
        log.info("getAllCompanies() returning {} companies", allCompanies != null ? allCompanies.size() : 0);
        log.debug("[MODEL TOOL] {} Companies fetched", allCompanies.size());
        return allCompanies;
    }

    // filter tool
    /**
     * filtered deals based on parameters
     *
     * @param dealNames  model input dela names
     * @param companies model input companies
     * @param funds model input funds
     * @param countries model input countries
     * @param dealTypes model input types
     * @param statuses model input statuses
     * @param sectors model input sectors
     * @return filtered deals
     */
    @Override
    public ExplainableModelResponse<List<DealMiniModelDTO>> filterDeals(
            @ToolParam(required = false) List<String> dealNames,
            @ToolParam(required = false) List<String> companies,
            @ToolParam(required = false) List<String> funds,
            @ToolParam(required = false) List<String> countries,
            @ToolParam(required = false) List<String> dealTypes,
            @ToolParam(required = false) List<String> statuses,
            @ToolParam(required = false) List<String> sectors,
            @ToolParam(required = false) String dealState){


        ExplainableModelResponse<List<DealMiniModelDTO>> response = new ExplainableModelResponse<>();

        log.info("searchDeals() called -dealNames: {} ,companies: {}, funds: {}, countries: {}, dealTypes: {}, statuses : {} , sectors : {}, dealState : {}"
                , dealNames,companies, funds, countries, dealTypes, statuses, sectors, dealState);

        if (commonService.isNullOrEmpty(countries) &&
                commonService.isNullOrEmpty(dealNames) &&
                commonService.isNullOrEmpty(companies) &&
                commonService.isNullOrEmpty(sectors) &&
                commonService.isNullOrEmpty(statuses) &&
                commonService.isNullOrEmpty(funds) &&
                commonService.isNullOrEmpty(dealTypes)
        ) {
            log.warn("[MODEL TOOL] searchDeal called with no parameters — rejected");
            response.error(
                    "No filters were provided. Please specify at least one criterion such as deal name, company name, fund name, country, deal type, status or sector.",
                    "verify user query, rectify parameters then recall filterDeals");
            return response;
        }

        // resolve types
        List<DealTypeEnum> matchedTypes = resolveTypes(response,dealTypes);
        if (matchedTypes == null) return response;

        DealFilterDto filter = new DealFilterDto();
        // resolve companies
        List<Long> matchedCompanyIds = resolveCompanies(response, companies);
        if (matchedCompanyIds == null) return response;
        // resolve funds
        List<Long> matchedFundsIds = resolveFunds(response, funds);
        if (matchedFundsIds == null) return response;
        filter.setFunds(matchedFundsIds);
        // resolve deal names
        List<String> matchedDealNames = resolveDealNames(response, dealNames);
        if (matchedDealNames == null) return response;
        // resolve statuses
        List<String> matchedStatuses = resolveStatuses(response, statuses);
        if (matchedStatuses == null) return response;
        filter.setStatus(matchedStatuses);
        // resolve sectors
        List<Long> matchedSectors = resolveSectors(response, sectors);
        if (matchedSectors == null) return response;
        filter.setSector(matchedSectors);
        // resolve countries
        List<Long> countryIds = commonService.resolveCountryIds(response, commonService.resolveAll(countries));
        if (countryIds == null) return response;
        filter.setLocations(countryIds);

        if(!Objects.equals(dealState, "all") && !Objects.equals(dealState, "active") && !Objects.equals(dealState, "dead")){
            dealState = null;
        }
        List<DealMiniModelDTO> results =
                dealService.getDealForModel(matchedCompanyIds, matchedTypes, matchedDealNames, filter, dealState)
                        .stream()
                        .map(dealMapper::dealToDealMiniModelDTO)
                        .toList();

        if (results.isEmpty()) {
            response.noResults("No deals found.",null);
            return response;
        }

        response.success(results,  " Found : " + results.size() + " Deals.");
        log.info("searchDeals() returning {} results", results.size());
        return response;
    }

    private List<Long> resolveSectors(ExplainableModelResponse<List<DealMiniModelDTO>> response, List<String> sectors) {
        if(commonService.isNullOrEmpty(sectors)) return List.of();
        Map<String, SectorDto> nameToSector =new HashMap<>();
        List<String> allSectors = new ArrayList<>();

        parameterService.getSectors().forEach(s-> {
            nameToSector.put(s.getName(),s);
            allSectors.add(s.getName());
        });
        List<String> matchedSectors = AgenticUtils.resolveMatchesWithSimilaritySearch(sectors, new ArrayList<>(nameToSector.keySet()),null);

        List<Long> resolvedSectorIds = new ArrayList<>();
        for (String i :matchedSectors){
            resolvedSectorIds.addAll(getSectorIds(nameToSector.get(i)));
        }
        if (matchedSectors.isEmpty()){
            response.error("No matching sector in the system for :" + sectors,"Existing sectors are : " +  allSectors);
            return null;
        }
        response.appendExplanation(" Matched sectors " + matchedSectors +
                " based on input " + sectors+".");
        return resolvedSectorIds;
    }

    private List<Long> getSectorIds(SectorDto sector){
        List<Long> sectorsIds = new ArrayList<>();
        sectorsIds.add(sector.getId());
        if (sector.getGroupIdustries() != null) {
            sector.getGroupIdustries().forEach(gi -> {
                sectorsIds.add(gi.getId());
                if (gi.getIndustries() != null) {
                    gi.getIndustries().forEach(i ->
                            sectorsIds.add(i.getId()));
                }
            });
        }
        return sectorsIds;
    }

    private List<String> resolveStatuses(ExplainableModelResponse<List<DealMiniModelDTO>> response, List<String> statuses) {
        if(commonService.isNullOrEmpty(statuses)) return List.of();
        List<String> allStatus = dealService.getDealStatus();
        List<String> matchedStatuses = AgenticUtils.resolveMatchesWithSimilaritySearch(statuses, allStatus, null);

        if (matchedStatuses.isEmpty()){
            response.error("No matching status in the system for :" + statuses,"Existing statuses are : " +  allStatus);
            return null;
        }
        response.appendExplanation(" Matched statuses " + matchedStatuses +
                " based on input " + statuses+".");
        return matchedStatuses;
    }

    /**
     * Resolved deal names using similarity search against known deal names
     * @param response
     * @param deals
     * @return
     */
    @Override
    public List<String> resolveDealNames(ExplainableModelResponse<?> response, List<String> deals) {
        if(commonService.isNullOrEmpty(deals)) return List.of();
        List<String> allDeals = dealService.getDealNamesForModel(null);
        List<String> matchedDeals = AgenticUtils.resolveMatchesWithSimilaritySearch(deals, allDeals, null);

        if (matchedDeals.isEmpty()){
            response.error("No matching deal in the system for :" + deals,"Existing deals are : " +  allDeals);
            return null;
        }
        response.appendExplanation(" Matched deals " + matchedDeals +
                " based on input " + deals+".");
        return matchedDeals;
    }

    /**
     * Resolved funds using similarity search against known funds
     * @param response
     * @param funds
     * @return matched fund ids
     */
    private List<Long> resolveFunds(ExplainableModelResponse<?> response, List<String> funds) {
        if (commonService.isNullOrEmpty(funds)) return List.of();
        Map<String, Long> nameToFund = new HashMap<>();
        List<String> allFunds = new ArrayList<>();

        fundService.getAllAccessibleFunds()
                .forEach(fund -> {
                    nameToFund.put(fund.getName(), fund.getId());
                    allFunds.add(fund.getName());
                });

        List<String> matchedFunds = AgenticUtils.resolveMatchesWithSimilaritySearch(funds, allFunds, 0.9);
        List<Long> resolvedFundIds = new ArrayList<>();
        for (String i :matchedFunds){
            resolvedFundIds.add(nameToFund.get(i));
        }
        if (matchedFunds.isEmpty()){
            response.error("No matching fund in the system for :" + funds,"Existing funds are : " +  allFunds);
            return null;
        }
        response.appendExplanation(" Matched funds " + matchedFunds +
                " based on input " + funds+".");
        return resolvedFundIds;
    }

    /**
     * Resolves types using similarity search against known types.
     *
     * @param response
     * @param types user input types
     * @return matched types
     */
    public List<DealTypeEnum> resolveTypes(ExplainableModelResponse<?> response, List<String> types){
        if (commonService.isNullOrEmpty(types)) return new ArrayList<>();
        Map<String,DealTypeEnum> valueToType = new HashMap<>();
        List<String> allTypes = new ArrayList<>();

        dealParameterService.getInvestmentTypesParameter()
                .forEach(parameter -> {
                    valueToType.put(parameter.getValue(), parameter.getInvestmentType());
                    allTypes.add(parameter.getValue());
                });

        List<String> matchedTypes = AgenticUtils.resolveMatchesWithSimilaritySearch(types, allTypes, 0.9);
        List<DealTypeEnum> resolvedTypes = new ArrayList<>();

        for (String i :matchedTypes){
            resolvedTypes.add(valueToType.get(i));
        }
        if (matchedTypes.isEmpty()){
            response.error("No matching type in the system for :" + types,"Existing types are : " +  allTypes);
            return null;
        }
        response.appendExplanation(" Matched deal investment types " + matchedTypes +
                " based on input " + types+".");
        return resolvedTypes;
    }

    /**
     * Resolves companies using similarity search against known companies.
     *
     * @param response
     * @param companies
     * @return
     */
    private List<Long> resolveCompanies(ExplainableModelResponse<?> response, List<String> companies) {
        if (commonService.isNullOrEmpty(companies)) return List.of();
        Map<String, Long> nameToCompany = new HashMap<>();
        List<String> allCompanyNames = new ArrayList<>();

        companySummaryService.getAllAccessibleCompanies()

                .forEach(company -> {
                    nameToCompany.put(company.getName(), company.getId());
                    allCompanyNames.add(company.getName());
                });

        List<String> matchedCompanies = AgenticUtils.resolveMatchesWithSimilaritySearch(companies, allCompanyNames, 0.9);
        List<Long> resolvedCompanyIds = new ArrayList<>();

        for (String i :matchedCompanies){
            resolvedCompanyIds.add(nameToCompany.get(i));
        }
        if (matchedCompanies.isEmpty()){
            response.error("No matching company in the system for :" + companies,"Existing companies are : " +  allCompanyNames);
            return null;
        }
        response.appendExplanation(" Matched companies " + matchedCompanies +
                " based on input " + companies+".");
        return resolvedCompanyIds;
    }

}