package com.africinvest.erp.agentic.tool.fundRaisingTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.fundRaising.EventDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingActivityFilterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingFilterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingGridDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingSnapshotDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.service.Crm.IActivityFundRaisingService;
import com.africinvest.erp.service.Fund.IFundRaisingEventsService;
import com.africinvest.erp.service.Fund.IFundRaisingService;
import com.africinvest.erp.service.Fund.IFundRaisingSnapshotService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FundRaisingToolImpl implements IFundRaisingTool {

    private final IFundRaisingService         fundRaisingService;
    private final IFundRaisingSnapshotService  fundRaisingSnapshotService;
    private final IActivityFundRaisingService  activityFundRaisingService;
    private final IFundRaisingEventsService    fundRaisingEventsService;
    private final ICommonService               commonService;
    private final IParameterService            parameterService;
    private final IParameterTypesService       parameterTypesService;
    private final IFundService fundService;
    private final IInvestorService             investorService;

    // ── LOOKUP TOOLS ─────────────────────────────────────────────────────────

    @Override
    public List<String> getAllFundNames() {
        log.info("[MODEL TOOL] getAllFundNames called");
        List<String> names = fundRaisingService.getAllFundRaisingNamesForModel();
        log.debug("[MODEL TOOL] {} fund names fetched", names.size());
        return names;
    }

    @Override
    public List<String> getAllInvestorNames() {
        log.info("[MODEL TOOL] getAllInvestorNames called");
        List<String> names = investorService.getAllInvestorNames();
        log.debug("[MODEL TOOL] {} investor names fetched", names.size());
        return names;
    }

    @Override
    public List<String> getAllFundRaisingStatuses() {
        log.info("[MODEL TOOL] getAllFundRaisingStatuses called");
        List<String> statuses = parameterTypesService
                .getCollectionByType(ParameterTypeEnum.FUND_RAISING_STATUS)
                .stream()
                .map(ParameterDto::getValue)
                .filter(v -> v != null && !v.isBlank())
                .toList();
        log.debug("[MODEL TOOL] {} fundraising statuses fetched", statuses.size());
        return statuses;
    }

    @Override
    public List<String> getAllFundRaisingTemperatures() {
        log.info("[MODEL TOOL] getAllFundRaisingTemperatures called");
        List<String> temperatures = parameterService
                .getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL)
                .stream()
                .map(ParameterDto::getValue)
                .filter(v -> v != null && !v.isBlank())
                .toList();
        log.debug("[MODEL TOOL] {} fundraising temperatures fetched", temperatures.size());
        return temperatures;
    }

    // ── FILTER TOOLS ─────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ExplainableModelResponse<ResultListWrapper<FundRaisingGridDto>> getFundRaisingOpportunitiesList(
            Integer page,
            Integer itemPerPage,
            String sortField,
            String order,
            String groupByField,
            String searchTerm,
            List<String> fundNames,
            List<String> statusValues,
            List<String> temperatureValues,
            List<String> investorNames,
            List<String> vehicleNames) {

        ExplainableModelResponse<ResultListWrapper<FundRaisingGridDto>> response = new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] getFundRaisingOpportunitiesList called — fundNames: {}, statusValues: {}, temperatureValues: {}, investorNames: {}, vehicleNames: {}",
                fundNames, statusValues, temperatureValues, investorNames, vehicleNames);

        List<String> matchedFundNames = resolveFundNames(response, fundNames);
        if (matchedFundNames == null) return response;

        List<String> matchedInvestorNames = resolveInvestorNames(response, investorNames);
        if (matchedInvestorNames == null) return response;

        List<String> matchedStatuses = resolveStatuses(response, statusValues);
        if (matchedStatuses == null) return response;

        List<String> matchedTemperatures = resolveTemperatures(response, temperatureValues);
        if (matchedTemperatures == null) return response;

        int pageNum    = page != null ? page : 1;
        int pageSize   = itemPerPage != null ? itemPerPage : 20;
        String sortBy  = sortField != null ? sortField : "creationDate";
        String sortOrd = order != null ? order : "DESC";
        String groupBy = groupByField != null ? groupByField : "";
        String search  = searchTerm != null ? searchTerm : "";

        PageRequest pageRequest        = PageRequest.of(pageNum - 1, pageSize);
        SpecificationConfig specConfig = new SpecificationConfig(sortBy, sortOrd, groupBy, search);

        FundRaisingFilterDto filter = fundRaisingService.buildFundRaisingFilter(
                matchedFundNames.isEmpty()     ? null : matchedFundNames,
                matchedStatuses.isEmpty()      ? null : matchedStatuses,
                matchedTemperatures.isEmpty()  ? null : matchedTemperatures,
                matchedInvestorNames.isEmpty() ? null : matchedInvestorNames,
                commonService.isNullOrEmpty(vehicleNames) ? null : vehicleNames
        );

        ResultListWrapper<FundRaisingGridDto> result =
                fundRaisingService.getFundRaisingPage(filter, pageRequest, specConfig, null);

        if (result.getResults().isEmpty()) {
            response.noResults("No fundraising opportunities found.", null);
            return response;
        }

        response.success(result, "Found: " + result.getCount() + " fundraising opportunity/ies.");
        log.info("[MODEL TOOL] getFundRaisingOpportunitiesList returning {} results", result.getCount());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ExplainableModelResponse<String> getFundRaisingOpportunitiesFormatted(
            Integer page,
            Integer itemPerPage,
            String searchTerm,
            List<String> fundNames,
            List<String> statusValues,
            List<String> temperatureValues,
            List<String> investorNames,
            List<String> vehicleNames) {

        ExplainableModelResponse<String> response = new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] getFundRaisingOpportunitiesFormatted called — fundNames: {}, statusValues: {}, temperatureValues: {}, investorNames: {}, vehicleNames: {}",
                fundNames, statusValues, temperatureValues, investorNames, vehicleNames);

        List<String> matchedFundNames = resolveFundNames(response, fundNames);
        if (matchedFundNames == null) return response;

        List<String> matchedInvestorNames = resolveInvestorNames(response, investorNames);
        if (matchedInvestorNames == null) return response;

        List<String> matchedStatuses = resolveStatuses(response, statusValues);
        if (matchedStatuses == null) return response;

        List<String> matchedTemperatures = resolveTemperatures(response, temperatureValues);
        if (matchedTemperatures == null) return response;

        int pageNum   = page != null ? page : 1;
        int pageSize  = itemPerPage != null ? itemPerPage : 20;
        String search = searchTerm != null ? searchTerm : "";

        PageRequest pageRequest        = PageRequest.of(pageNum - 1, pageSize);
        SpecificationConfig specConfig = new SpecificationConfig("creationDate", "DESC", "", search);

        FundRaisingFilterDto filter = fundRaisingService.buildFundRaisingFilter(
                matchedFundNames.isEmpty()     ? null : matchedFundNames,
                matchedStatuses.isEmpty()      ? null : matchedStatuses,
                matchedTemperatures.isEmpty()  ? null : matchedTemperatures,
                matchedInvestorNames.isEmpty() ? null : matchedInvestorNames,
                commonService.isNullOrEmpty(vehicleNames) ? null : vehicleNames
        );

        ResultListWrapper<FundRaisingGridDto> result =
                fundRaisingService.getFundRaisingPage(filter, pageRequest, specConfig, null);

        if (result.getResults().isEmpty()) {
            response.noResults("No fundraising opportunities found.", null);
            return response;
        }

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (FundRaisingGridDto opportunity : result.getResults()) {
            count++;
            sb.append("\n### ").append(opportunity.getFundRaisingName() != null ? opportunity.getFundRaisingName() : "Unnamed").append("\n");

            String investor = opportunity.getInvestor() != null && opportunity.getInvestor().getName() != null
                    ? opportunity.getInvestor().getName() : "N/A";
            sb.append("- **Investor**: ").append(investor).append("\n");

            String vehicle = opportunity.getInvestorVehicle() != null && opportunity.getInvestorVehicle().getName() != null
                    ? opportunity.getInvestorVehicle().getName() : "N/A";
            sb.append("- **Vehicle**: ").append(vehicle).append("\n");

            String temperature = opportunity.getTemperature() != null && opportunity.getTemperature().getValue() != null
                    ? opportunity.getTemperature().getValue() : "N/A";
            sb.append("- **Temperature**: ").append(temperature).append("\n");

            String amount = opportunity.getAmount() != null
                    ? String.format("%,.2f", opportunity.getAmount()) : "N/A";
            sb.append("- **Amount**: ").append(amount).append("\n");

            String status = opportunity.getFundRaisingStatus() != null && opportunity.getFundRaisingStatus().getValue() != null
                    ? opportunity.getFundRaisingStatus().getValue() : "N/A";
            sb.append("- **Status**: ").append(status).append("\n");

            String lead = "TBD";
            if (opportunity.getSource() != null && !opportunity.getSource().isEmpty()) {
                lead = opportunity.getSource().stream()
                        .map(u -> u.getFirstName() != null ? u.getFirstName() : "")
                        .collect(Collectors.joining(", "));
            }
            sb.append("- **Internal Lead**: ").append(lead).append("\n");

            String nextAction = "TBD";
            if (opportunity.getActions() != null && !opportunity.getActions().isEmpty()) {
                nextAction = opportunity.getActions().get(0).getNote() != null
                        ? opportunity.getActions().get(0).getNote() : "TBD";
            }
            sb.append("- **Next Action**: ").append(nextAction).append("\n");

            if (count < result.getResults().size()) sb.append("---\n");
        }
        sb.append("\n\nTotal: ").append(count).append(" opportunities found.");

        response.success(sb.toString(), "Found: " + count + " fundraising opportunity/ies.");
        log.info("[MODEL TOOL] getFundRaisingOpportunitiesFormatted returning {} results", count);
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ExplainableModelResponse<Map<String, List<FundRaisingSnapshotDto>>> getFundRaisingDashboard(
            Integer page,
            Integer itemPerPage) {

        ExplainableModelResponse<Map<String, List<FundRaisingSnapshotDto>>> response = new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] getFundRaisingDashboard called — page: {}, itemPerPage: {}", page, itemPerPage);

        int pageNum  = page != null ? page : 1;
        int pageSize = itemPerPage != null ? itemPerPage : 10;

        LinkedHashMap<String, List<FundRaisingSnapshotDto>> snapshots =
                fundRaisingSnapshotService.getFundRaisingSnapshots(pageNum, pageSize);

        if (snapshots == null || snapshots.isEmpty()) {
            response.noResults("No fundraising snapshots available.", null);
            return response;
        }

        response.success(snapshots, "Found: " + snapshots.size() + " snapshot(s).");
        log.info("[MODEL TOOL] getFundRaisingDashboard returning {} snapshots", snapshots.size());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ExplainableModelResponse<List<ActivityFundRaisingDto>> getFundRaisingActivities(
            Integer page,
            Integer itemPerPage,
            String sortField,
            String order,
            String searchTerm,
            List<String> fundNames,
            List<String> investorNames) {

        ExplainableModelResponse<List<ActivityFundRaisingDto>> response = new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] getFundRaisingActivities called — fundNames: {}, investorNames: {}",
                fundNames, investorNames);

        List<Long> matchedFundIds = resolveFundIds(response, fundNames);
        if (matchedFundIds == null) return response;

        List<Long> matchedInvestorIds = resolveInvestorIds(response, investorNames);
        if (matchedInvestorIds == null) return response;

        int pageNum    = page != null ? page : 1;
        int pageSize   = itemPerPage != null ? itemPerPage : 20;
        String sortBy  = sortField != null ? sortField : "introducedDate";
        String sortOrd = order != null ? order : "DESC";
        String search  = searchTerm != null ? searchTerm : "";

        PageRequest pageRequest        = PageRequest.of(pageNum - 1, pageSize);
        SpecificationConfig specConfig = new SpecificationConfig(sortBy, sortOrd, "", search);

        FundRaisingActivityFilterDto filter = new FundRaisingActivityFilterDto();
        if (!matchedFundIds.isEmpty())     filter.setFunds(matchedFundIds);
        if (!matchedInvestorIds.isEmpty()) filter.setInvestors(matchedInvestorIds);

        ResultListWrapper<ActivityFundRaisingDto> result =
                activityFundRaisingService.getFundRaisingActivitiesPage(filter, pageRequest, specConfig);

        if (result.getResults().isEmpty()) {
            response.noResults("No fundraising activities found.", null);
            return response;
        }

        response.success(result.getResults().stream().toList(), "Found: " + result.getCount() + " activity/ies.");
        log.info("[MODEL TOOL] getFundRaisingActivities returning {} results", result.getCount());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ExplainableModelResponse<List<EventDto>> getFundRaisingEvents(
            Integer page,
            Integer itemPerPage,
            String sortField,
            String order,
            String searchTerm,
            String displayEventParam,
            String fundName) {

        ExplainableModelResponse<List<EventDto>> response = new ExplainableModelResponse<>();

        log.info("[MODEL TOOL] getFundRaisingEvents called — fundName: {}", fundName);

        Long matchedFundId = resolveSingleFundId(response, fundName);
        if (matchedFundId == null && fundName != null) return response;

        int pageNum    = page != null ? page : 1;
        int pageSize   = itemPerPage != null ? itemPerPage : 20;
        String sortBy  = sortField != null ? sortField : "id";
        String sortOrd = order != null ? order : "DESC";
        String search  = searchTerm != null ? searchTerm : "";
        String display = displayEventParam != null ? displayEventParam : "all";

        PageRequest pageRequest        = PageRequest.of(pageNum - 1, pageSize);
        SpecificationConfig specConfig = new SpecificationConfig(sortBy, sortOrd, "", search);

        ResultListWrapper<EventDto> result =
                fundRaisingEventsService.getFundRaisingEventPage(pageRequest, display, matchedFundId, specConfig);

        if (result.getResults().isEmpty()) {
            response.noResults("No fundraising events found.", null);
            return response;
        }

        response.success(result.getResults().stream().toList(), "Found: " + result.getCount() + " event(s).");
        log.info("[MODEL TOOL] getFundRaisingEvents returning {} results", result.getCount());
        return response;
    }

    // ── RESOLVERS ─────────────────────────────────────────────────────────────

    private List<String> resolveFundNames(ExplainableModelResponse<?> response, List<String> fundNames) {
        if (commonService.isNullOrEmpty(fundNames)) return List.of();

        List<String> allFundNames = fundRaisingService.getAllFundRaisingNamesForModel();
        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(fundNames, allFundNames, null);

        if (matched.isEmpty()) {
            response.error("No matching fund in the system for: " + fundNames,
                    "Existing funds are: " + allFundNames);
            return null;
        }

        response.appendExplanation(" Matched funds " + matched + " based on input " + fundNames + ".");
        return matched;
    }

    private List<String> resolveInvestorNames(ExplainableModelResponse<?> response, List<String> investorNames) {
        if (commonService.isNullOrEmpty(investorNames)) return List.of();

        List<String> allInvestorNames = investorService.getAllInvestorNames();
        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(investorNames, allInvestorNames, null);

        if (matched.isEmpty()) {
            response.error("No matching investor in the system for: " + investorNames,
                    "Existing investors are: " + allInvestorNames);
            return null;
        }

        response.appendExplanation(" Matched investors " + matched + " based on input " + investorNames + ".");
        return matched;
    }

    private List<Long> resolveFundIds(ExplainableModelResponse<?> response, List<String> fundNames) {
        if (commonService.isNullOrEmpty(fundNames)) return List.of();

        List<String> matchedNames = resolveFundNames(response, fundNames);
        if (matchedNames == null) return null;

        return fundService.findFundIdsByShortNames(matchedNames);
    }

    private List<Long> resolveInvestorIds(ExplainableModelResponse<?> response, List<String> investorNames) {
        if (commonService.isNullOrEmpty(investorNames)) return List.of();

        List<String> matchedNames = resolveInvestorNames(response, investorNames);
        if (matchedNames == null) return null;

        return investorService.findInvestorIdsByNames(matchedNames);
    }

    private Long resolveSingleFundId(ExplainableModelResponse<?> response, String fundName) {
        if (fundName == null || fundName.isBlank()) return null;

        List<String> matched = resolveFundNames(response, List.of(fundName));
        if (matched == null || matched.isEmpty()) return null;

        return fundService.findFundIdByShortName(matched.get(0)).orElse(null);
    }

    private List<String> resolveStatuses(ExplainableModelResponse<?> response, List<String> statuses) {
        if (commonService.isNullOrEmpty(statuses)) return List.of();

        List<String> allStatuses = parameterTypesService
                .getCollectionByType(ParameterTypeEnum.FUND_RAISING_STATUS)
                .stream()
                .map(ParameterDto::getValue)
                .filter(v -> v != null && !v.isBlank())
                .toList();

        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(statuses, allStatuses, null);

        if (matched.isEmpty()) {
            response.error("No matching fundraising status in the system for: " + statuses,
                    "Existing statuses are: " + allStatuses);
            return null;
        }

        response.appendExplanation(" Matched statuses " + matched + " based on input " + statuses + ".");
        return matched;
    }

    private List<String> resolveTemperatures(ExplainableModelResponse<?> response, List<String> temperatures) {
        if (commonService.isNullOrEmpty(temperatures)) return List.of();

        List<String> allTemperatures = parameterService
                .getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL)
                .stream()
                .map(ParameterDto::getValue)
                .filter(v -> v != null && !v.isBlank())
                .toList();

        List<String> matched = AgenticUtils.resolveMatchesWithSimilaritySearch(temperatures, allTemperatures, null);

        if (matched.isEmpty()) {
            response.error("No matching temperature in the system for: " + temperatures,
                    "Existing temperatures are: " + allTemperatures);
            return null;
        }

        response.appendExplanation(" Matched temperatures " + matched + " based on input " + temperatures + ".");
        return matched;
    }
}