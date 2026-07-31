package com.africinvest.erp.agentic.tool.companyTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFilterCriteria;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Company.ICompanySummaryService;
import com.africinvest.erp.service.Parameter.ICountryService;
import com.africinvest.erp.service.Parameter.IOfficeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanySearchToolImpl implements ICompanySearchTool {

    private final ICompanyService        companyService;
    private final ICompanySummaryService companySummaryService;
    private final ICommonService         commonService;
    private final ICountryService        countryService;
    private final IOfficeService         officeService;
    private final AIUserRepository       aiUserRepository;

    // ── LOOKUP TOOLS ─────────────────────────────────────────────────────────

    @Override
    public List<String> getAllCompanyNames() {
        log.info("[MODEL TOOL] getAllCompanyNames called");
        List<String> names = companyService.getAllCompanyNamesForModel();
        log.debug("[MODEL TOOL] {} company names fetched", names.size());
        return names;
    }

    @Override
    public List<String> getAllCompanyCategories() {
        log.info("[MODEL TOOL] getAllCompanyCategories called");
        List<String> categories = Arrays.stream(AfricinvestEntityCategoryEnum.values())
                .map(Enum::name)
                .toList();
        log.debug("[MODEL TOOL] {} categories fetched", categories.size());
        return categories;
    }

    @Override
    public List<String> getAllCompanyStatuses() {
        log.info("[MODEL TOOL] getAllCompanyStatuses called");
        List<String> statuses = Arrays.stream(CompanyDynamicStatusEnum.values())
                .map(Enum::name)
                .toList();
        log.debug("[MODEL TOOL] {} statuses fetched", statuses.size());
        return statuses;
    }

    @Override
    public List<String> getAllCompanyCountries() {
        log.info("[MODEL TOOL] getAllCompanyCountries called");
        List<String> countries = countryService.getAllActiveCountries();
        log.debug("[MODEL TOOL] {} countries fetched", countries.size());
        return countries;
    }

    @Override
    public List<String> getAllCompanySectors() {
        log.info("[MODEL TOOL] getAllCompanySectors called");
        List<String> sectors = companyService.getAllCompanySectors() ;
        log.debug("[MODEL TOOL] {} sectors fetched", sectors.size());
        return sectors;
    }

    @Override
    public List<String> getAllCompanyOwners() {
        log.info("[MODEL TOOL] getAllCompanyOwners called");
        List<String> owners = aiUserRepository.findAllNames();
        log.debug("[MODEL TOOL] {} owners fetched", owners.size());
        return owners;
    }

    @Override
    public List<String> getAllCompanyOffices() {
        log.info("[MODEL TOOL] getAllCompanyOffices called");
        List<String> offices = officeService.getAllOffices()
                .stream()
                .map(office -> office.getOfficeName())
                .filter(name -> name != null && !name.isBlank())
                .toList();
        log.debug("[MODEL TOOL] {} offices fetched", offices.size());
        return offices;
    }

    // ── FILTER TOOL ──────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<CompanyAgentDto>> searchCompanies(
            @ToolParam(required = false) List<String> companyNames,
            @ToolParam(required = false) List<String> countries,
            @ToolParam(required = false) List<String> categories,
            @ToolParam(required = false) List<String> statuses,
            @ToolParam(required = false) List<String> sectors,
            @ToolParam(required = false) List<String> owners,
            @ToolParam(required = false) List<String> offices,
            @ToolParam(required = false) List<String> linkedEntities) {

        ExplainableModelResponse<List<CompanyAgentDto>> response = new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] searchCompanies called — companyNames: {}, countries: {}, categories: {}, statuses: {}, sectors: {}, owners: {}, offices: {}, linkedEntities: {}",
                companyNames, countries, categories, statuses, sectors, owners, offices, linkedEntities);

        if (commonService.isNullOrEmpty(companyNames)    &&
                commonService.isNullOrEmpty(countries)   &&
                commonService.isNullOrEmpty(categories)  &&
                commonService.isNullOrEmpty(statuses)    &&
                commonService.isNullOrEmpty(sectors)     &&
                commonService.isNullOrEmpty(owners)      &&
                commonService.isNullOrEmpty(offices)     &&
                commonService.isNullOrEmpty(linkedEntities)) {
            log.warn("[MODEL TOOL] searchCompanies called with no parameters — rejected");
            response.error(
                    "No filters were provided. Please specify at least one criterion.",
                    "Verify user query, rectify parameters then recall searchCompanies.");
            return response;
        }

        List<String> matchedNames = resolveCompanyNames(response, companyNames);
        if (matchedNames == null) return response;

        List<String> matchedCountries = resolveCountries(response, countries);
        if (matchedCountries == null) return response;

        List<String> matchedCategories = resolveCategories(response, categories);
        if (matchedCategories == null) return response;

        List<String> matchedStatuses = resolveStatuses(response, statuses);
        if (matchedStatuses == null) return response;

        List<String> matchedSectors = resolveSectors(response, sectors);
        if (matchedSectors == null) return response;

        List<String> matchedOwners = resolveOwners(response, owners);
        if (matchedOwners == null) return response;

        List<String> matchedOffices = resolveOffices(response, offices);
        if (matchedOffices == null) return response;

        CompanyAgentFilterCriteria filter = new CompanyAgentFilterCriteria(
                matchedNames.isEmpty()      ? null : matchedNames.get(0),
                null,
                matchedStatuses.isEmpty()   ? null : matchedStatuses,
                matchedSectors.isEmpty()    ? null : matchedSectors,
                matchedOwners.isEmpty()     ? null : matchedOwners,
                null,
                matchedCategories.isEmpty() ? null : matchedCategories,
                matchedCountries.isEmpty()  ? null : matchedCountries,
                matchedOffices.isEmpty()    ? null : matchedOffices,
                commonService.isNullOrEmpty(linkedEntities) ? null : linkedEntities
        );

        List<CompanyAgentDto> results = companySummaryService.getCompanyAgentListByAnyCriteria(filter);

        if (results.isEmpty()) {
            response.noResults("No companies found.", null);
            return response;
        }

        response.success(results, "Found: " + results.size() + " company/companies.");
        log.info("[MODEL TOOL] searchCompanies returning {} results", results.size());
        return response;
    }

    // ── RESOLVERS ────────────────────────────────────────────────────────────

    @Override
    public List<String> resolveCompanyNames(ExplainableModelResponse<?> response, List<String> companyNames) {
        if (commonService.isNullOrEmpty(companyNames)) return List.of();

        List<String> allNames = companyService.getAllCompanyNamesForModel();
        List<String> matchedNames = AgenticUtils.resolveMatchesWithSimilaritySearch(companyNames, allNames, null);

        if (matchedNames.isEmpty()) {
            response.error(
                    "No matching company in the system for: " + companyNames,
                    "Existing companies are: " + allNames);
            return null;
        }

        response.appendExplanation(" Matched companies " + matchedNames +
                " based on input " + companyNames + ".");
        return matchedNames;
    }

    private List<String> resolveCountries(ExplainableModelResponse<?> response, List<String> countries) {
        if (commonService.isNullOrEmpty(countries)) return List.of();

        List<String> allCountries = countryService.getAllActiveCountries();
        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(countries, allCountries, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching country in the system for: " + countries,
                    "Existing countries are: " + allCountries);
            return null;
        }

        response.appendExplanation(" Matched countries " + matched + " based on input " + countries + ".");
        return matched;
    }

    private List<String> resolveCategories(ExplainableModelResponse<?> response, List<String> categories) {
        if (commonService.isNullOrEmpty(categories)) return List.of();

        List<String> allCategories = Arrays.stream(AfricinvestEntityCategoryEnum.values())
                .map(Enum::name)
                .toList();

        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(categories, allCategories, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching category in the system for: " + categories,
                    "Existing categories are: " + allCategories);
            return null;
        }

        response.appendExplanation(" Matched categories " + matched + " based on input " + categories + ".");
        return matched;
    }

    private List<String> resolveStatuses(ExplainableModelResponse<?> response, List<String> statuses) {
        if (commonService.isNullOrEmpty(statuses)) return List.of();

        List<String> allStatuses = Arrays.stream(CompanyDynamicStatusEnum.values())
                .map(Enum::name)
                .toList();

        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(statuses, allStatuses, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching status in the system for: " + statuses,
                    "Existing statuses are: " + allStatuses);
            return null;
        }

        response.appendExplanation(" Matched statuses " + matched + " based on input " + statuses + ".");
        return matched;
    }

    private List<String> resolveSectors(ExplainableModelResponse<?> response, List<String> sectors) {
        if (commonService.isNullOrEmpty(sectors)) return List.of();

        List<String> allSectors = companyService.getAllCompanySectors() ;
        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(sectors, allSectors, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching sector in the system for: " + sectors,
                    "Existing sectors are: " + allSectors);
            return null;
        }

        response.appendExplanation(" Matched sectors " + matched + " based on input " + sectors + ".");
        return matched;
    }

    private List<String> resolveOwners(ExplainableModelResponse<?> response, List<String> owners) {
        if (commonService.isNullOrEmpty(owners)) return List.of();

        List<String> allOwners = aiUserRepository.findAllNames();
        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(owners, allOwners, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching owner in the system for: " + owners,
                    "Existing owners are: " + allOwners);
            return null;
        }

        response.appendExplanation(" Matched owners " + matched + " based on input " + owners + ".");
        return matched;
    }

    private List<String> resolveOffices(ExplainableModelResponse<?> response, List<String> offices) {
        if (commonService.isNullOrEmpty(offices)) return List.of();

        List<String> allOffices = officeService.getAllOffices()
                .stream()
                .map(office -> office.getOfficeName())
                .filter(name -> name != null && !name.isBlank())
                .toList();

        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(offices, allOffices, null);

        if (matched.isEmpty()) {
            response.error(
                    "No matching office in the system for: " + offices,
                    "Existing offices are: " + allOffices);
            return null;
        }

        response.appendExplanation(" Matched offices " + matched + " based on input " + offices + ".");
        return matched;
    }
}