package com.africinvest.erp.agentic.tool.committeeTool;

import com.africinvest.erp.agentic.model.committee.CommitteeMeetingMiniModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.committee.CommitteeFilterDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.deal.DealSnapshotDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@Transactional(readOnly = true)
public class CommitteeSearchToolImpl implements ICommitteeSearchTool {
    private final IParameterTypesService parameterTypesService;
    private final IAfricinvestEntityService africinvestEntityService;
    private final IDealService dealService;
    private final IUserManagementService managementService;
    private final ICommitteeMeetingService committeeMeetingService;
    private final ParameterMapper parameterMapper;
    private final CommitteeMapper committeeMapper;
    private static final SpecificationConfig DEFAULT_DEAL_SPEC = new SpecificationConfig("id", "DESC", "", "");

    public CommitteeSearchToolImpl(IParameterTypesService parameterTypesService, IAfricinvestEntityService africinvestEntityService, IDealService dealService, IUserManagementService managementService, ICommitteeMeetingService committeeMeetingService, ParameterMapper parameterMapper, CommitteeMapper committeeMapper) {
        this.parameterTypesService = parameterTypesService;
        this.africinvestEntityService = africinvestEntityService;
        this.dealService = dealService;
        this.managementService = managementService;
        this.committeeMeetingService = committeeMeetingService;
        this.parameterMapper = parameterMapper;
        this.committeeMapper = committeeMapper;
    }

    @Override
    public ExplainableModelResponse<List<CommitteeMeetingMiniModelDTO>> filterCommittee(
            @ToolParam(required = false) List<String> types,
            @ToolParam(required = false) List<String> deals,
            @ToolParam(required = false) List<String> funds,
            @ToolParam(required = false) Date date,
            @ToolParam(required = false) List<String> locations,
            @ToolParam(required = false) List<String> participants) {

        log.info("[MODEL TOOL] filterCommittee called");

        ExplainableModelResponse<List<CommitteeMeetingMiniModelDTO>> response = new ExplainableModelResponse<>();

        if (allEmpty(types, deals, funds, locations, participants) && date == null) {
            log.warn("[MODEL TOOL] filterCommittee called with no parameters — rejected");
            response.error(
                    "No filters were provided. Please specify at least one criterion such as type, deal, fund, location, participant, or date.",
                    "rectify and recall this tool");
            return response;
        }

        CommitteeFilterDto filter = fuzzyMatchFilter(response, types, deals, funds, date, locations, participants);

        if (filter == null) {
            log.warn("[MODEL TOOL] Filter resolution failed — no matching results");
            return response;
        }

        List<CommitteeMeeting> committees = committeeMeetingService.getCommitteeForModel(filter);
        if (committees.isEmpty()) {
            response.noResults("No Committee meetings found.",null);
            return response;
        }

        // if the user doesn't filter by locations
        if (isNullOrEmpty(locations)) {
            log.debug("[MODEL TOOL] {} committees fetched", committees.size());
            List<CommitteeMeetingMiniModelDTO> result = committees.stream()
                    .map(committeeMapper::committeeMeetingToCommitteeMeetingMiniModelDTO)
                    .toList();
            response.success(result,  " Found : " + committees.size() + " Committee Meetings.");
        } else {
            filterByFreeTextLocation(response, committees, locations);

        }
        return response;

    }

    private void filterByFreeTextLocation(ExplainableModelResponse<List<CommitteeMeetingMiniModelDTO>>response, List<CommitteeMeeting> committees, List<String> locations) {
        List<String> candidateLocations = committees.stream()
                .map(c -> c.getCommitteeLocation() != null ? c.getCommitteeLocation().getValue() : null)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<String> resolvedLocations = AgenticUtils.resolveMatchesWithSimilaritySearch(locations, candidateLocations, null);

        if (resolvedLocations.isEmpty()) {
            log.warn("[MODEL TOOL] No free-text location match found for input: {}", locations);
            response.noResults( "No Committee meetings found with locations : " + locations,"Existing locations are  : " + candidateLocations);
        } else {
            Set<String> resolvedSet = resolvedLocations.stream()
                    .map(String::toLowerCase)
                    .collect(Collectors.toSet());
            List<CommitteeMeetingMiniModelDTO> result = committees.stream()
                    .filter(c ->
                            c.getCommitteeLocation() != null && resolvedSet.contains((c.getCommitteeLocation().getValue().toLowerCase())))
                    .map(committeeMapper::committeeMeetingToCommitteeMeetingMiniModelDTO)
                    .toList();
            log.debug("[MODEL TOOL] {} committees fetched", result.size());
            response.success(result,"Found : " + result.size() + " Committee meetings with locations : " + resolvedLocations);
        }

    }

    private boolean allEmpty(List<String> types, List<String> deals, List<String> funds, List<String> locations, List<String> participants) {
        return isNullOrEmpty(types) && isNullOrEmpty(deals) && isNullOrEmpty(funds)
                && isNullOrEmpty(locations) && isNullOrEmpty(participants);
    }

    @Override
    public CommitteeFilterDto fuzzyMatchFilter(ExplainableModelResponse<?> response, List<String> types, List<String> deals, List<String> funds, Date date, List<String> locations, List<String> participants) {

        List<ParameterDto> matchedTypes = matchTypes(response, types);
        if (matchedTypes == null) return null;

        List<Long> matchedDealIds = matchDealIds(response, deals);
        if (matchedDealIds == null) return null;

        List<Long> matchedFundIds = matchFundIds(response, funds);
        if (matchedFundIds == null) return null;

        List<AIUserDto> matchedParticipants = matchParticipants(response, participants);
        if (matchedParticipants == null) return null;


        CommitteeFilterDto filter = new CommitteeFilterDto();
        filter.setType(matchedTypes);
        filter.setDeals(matchedDealIds);
        filter.setFunds(matchedFundIds);
        filter.setParticipants(matchedParticipants);
        filter.setStartDate(date);
        return filter;

    }

    private @Nullable List<AIUserDto> matchParticipants(ExplainableModelResponse<?> response, List<String> participants) {
        if (isNullOrEmpty(participants)) return List.of();

        List<AIUserDto> allUsers =
                managementService.getAllActiveUsers();

        Map<String, AIUserDto> usersByName = allUsers.stream()
                .collect(Collectors.toMap(
                        AIUserDto::getFullName,
                        u -> u,
                        (existing, duplicate) -> existing
                ));

        List<String> matchedUserNames = AgenticUtils.resolveMatchesWithSimilaritySearch(
                participants, new ArrayList<>(usersByName.keySet()), null);

        List<AIUserDto> result = matchedUserNames.stream()
                .map(usersByName::get)
                .filter(Objects::nonNull)
                .toList();


        // if user requested participants but none matched → return null
        if (result.isEmpty()) {
            log.warn("[MODEL TOOL] No matching committee participants found for input: {}", participants);
            response.error("No matching participants in the system for :" + participants,"Existing participants are : " +  usersByName.keySet());
            return null;
        } else {
            response.appendExplanation(" Matched participants " + matchedUserNames +
                    " based on input " + participants);
        }
        return result;
    }

    private @Nullable List<Long> matchFundIds(ExplainableModelResponse<?> response, List<String> funds) {
        if (isNullOrEmpty(funds)) return List.of();

        List<AfricinvestEntityDto> allFunds = africinvestEntityService.getFoundFunds("");

        Map<String, Long> fundNameToId = allFunds.stream()
                .collect(Collectors.toMap(
                        AfricinvestEntityDto::getName,
                        AfricinvestEntityDto::getId,
                        (existing, duplicate) -> existing
                ));

        List<String> matchedFundNames = AgenticUtils.resolveMatchesWithSimilaritySearch(
                funds, new ArrayList<>(fundNameToId.keySet()), null);

        List<Long> matchedFundIds = matchedFundNames.stream()
                .map(fundNameToId::get)
                .filter(Objects::nonNull)
                .toList();

        // if user requested funds but none matched → return null
        if (matchedFundIds.isEmpty()) {
            log.warn("[MODEL TOOL] No matching funds found for input: {}", funds);
            response.error("No matching fund in the system for :" + funds, "Existing funds are : " + fundNameToId.keySet());
            return null;
        } else {
            response.appendExplanation(" Matched funds " + matchedFundNames +
                    " based on input " + funds);

        }

        return matchedFundIds;
    }

    private @Nullable List<Long> matchDealIds(ExplainableModelResponse<?> response, List<String> deals) {
        if (isNullOrEmpty(deals)) return List.of();
        List<DealSnapshotDto> allDeals = dealService.findAllActiveDealsSnapshot("active", "false", DEFAULT_DEAL_SPEC);

        Map<String, Long> dealNameToId = allDeals.stream()
                .collect(Collectors.toMap(
                        DealSnapshotDto::getDealName,
                        DealSnapshotDto::getId,
                        (existing, duplicate) -> existing
                ));

        List<String> matchedDealNames = AgenticUtils.resolveMatchesWithSimilaritySearch(
                deals, new ArrayList<>(dealNameToId.keySet()), null);

        List<Long> matchedDealIds = matchedDealNames.stream()
                .map(dealNameToId::get)
                .filter(Objects::nonNull)
                .toList();

        // if user requested deals but none matched → return null
        if (matchedDealIds.isEmpty()) {
            log.warn("[MODEL TOOL] No matching committee deals found for input: {}", deals);
            response.error("No matching deals in the system for :" + deals,"Existing deals are : " + dealNameToId.keySet());
            return null;
        } else {
            response.appendExplanation(" Matched deals " + matchedDealNames +
                    " based on input " + deals );
        }

        return matchedDealIds;
    }

    private @Nullable List<ParameterDto> matchTypes(ExplainableModelResponse<?> response, List<String> types) {
        if (isNullOrEmpty(types)) return List.of();

        List<Parameter> allTypes = parameterTypesService.getParameterByType(ParameterTypeEnum.COMMITTEE_MEMBER_TYPE);


        Map<String, Parameter> typesByValue = allTypes.stream()
                .collect(Collectors.toMap(
                        Parameter::getValue,
                        p -> p,
                        (existing, duplicate) -> existing
                ));


        List<String> matchedTypeNames = AgenticUtils.resolveMatchesWithSimilaritySearch(
                types,new ArrayList<>(typesByValue.keySet()), null);

        List<ParameterDto> matchedTypes = matchedTypeNames.stream()
                .map(typesByValue::get)
                .filter(Objects::nonNull)
                .map(parameterMapper::parameterToParameterDto)
                .toList();

        // if user requested types but none matched → return null
        if (matchedTypes.isEmpty()) {
            log.warn("[MODEL TOOL] No matching types found for input: {}", types);
            response.error("No matching types in the system for :" + types, "Existing types are: " + typesByValue.keySet());
            return null;
        } else {
            response.appendExplanation( " Matched types " + matchedTypeNames +
                    " based on input " + types);
        }
        return matchedTypes;
    }

    private boolean isNullOrEmpty(List<String> list) {
        return list == null || list.isEmpty();
    }

    @Override
    public List<ParameterModelDTO> getAllCommitteeTypes() {
        log.info("[MODEL TOOL] getAllCommitteeTypes called");
        List<ParameterModelDTO> types = parameterTypesService
                .getParameterByType(ParameterTypeEnum.COMMITTEE_MEMBER_TYPE)
                .stream()
                .map(parameterMapper::parameterToParameterModelDTO)
                .toList();
        log.debug("[MODEL TOOL] {} Committee types fetched", types.size());
        return types;
    }

    @Override
    public List<String> getAllCommitteeAvailableDeals() {
        log.info("[MODEL TOOL] Model called getAllAvailableDeals");
        List<String> deals = dealService.findAllActiveDealsSnapshot("active", "false", DEFAULT_DEAL_SPEC).stream().map(DealSnapshotDto::getDealName).toList();
        log.debug("[MODEL TOOL] {} Committee deals fetched", deals.size());
        return deals;
    }

    @Override
    public List<String> getAllCommitteeAvailableFunds() {
        log.info("[MODEL TOOL] Model called getAllAvailableFunds");
        List<AfricinvestEntityDto> funds = africinvestEntityService.getFoundFunds("");
        List<String> fundNames = funds.stream().map(AfricinvestEntityDto::getName).toList();
        log.debug("[MODEL TOOL] {} Committee funds fetched", fundNames.size());
        return fundNames;
    }

    @Override
    public List<ParameterModelDTO> getAllCommitteeAvailableLocations() {
        log.info("[MODEL TOOL] getAllAvailableLocations called");

        List<ParameterModelDTO> locations = parameterTypesService
                .getParameterByType(ParameterTypeEnum.COMMITTEE_LOCATION)
                .stream()
                .map(parameterMapper::parameterToParameterModelDTO)
                .toList();
        log.debug("[MODEL TOOL] {} Committee locations fetched:", locations.size());
        return locations;
    }

    @Override
    public List<String> getAllCommitteeAvailableParticipants() {
        log.info("[MODEL TOOL] getAllAvailableParticipants called");
        List<String> participants = managementService.getAllActiveUsers().stream().map(AIUserDto::getFullName).toList();
        log.debug("[MODEL TOOL] {} Committee participants fetched", participants.size());
        return participants;
    }

}
