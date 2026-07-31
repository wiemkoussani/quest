package com.africinvest.erp.agentic.tool.dealTool;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.deal.ActivityDealModelDTO;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.agentic.model.deal.AffiliateDealModelDTO;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.agentic.model.deal.ESGActionPlanModelDTO;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.domain.workflow.ChecklistInstance;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import com.africinvest.erp.agentic.model.deal.ChecklistDetailModelDTO;
import com.africinvest.erp.agentic.utils.ChecklistSubmissionParser;
import com.africinvest.erp.dto.commons.*;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueModelDto;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.deal.InstrumentModelDTO;
import com.africinvest.erp.agentic.model.deal.FollowUpSummaryModelDTO;
import com.africinvest.erp.agentic.model.deal.PostModelDTO;
import com.africinvest.erp.agentic.model.deal.ActionModelDTO;
import com.africinvest.erp.agentic.model.deal.ImpactDataModelDTO;
import com.africinvest.erp.dto.shareholding.*;
import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.agentic.model.deal.ProcessInstanceSummaryModelDTO;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.forum.PostRepository;
import com.africinvest.erp.repository.specification.FollowUpSpecification;
import com.africinvest.erp.repository.specification.PostSpecification;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.repository.workflow.WorkflowInstanceRepository;
import com.africinvest.erp.service.Audit.IAuditService;
import com.africinvest.erp.service.Commons.IFeesService;
import com.africinvest.erp.service.Company.*;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.Deal.*;
import com.africinvest.erp.service.Deliverables.IDealMetricsService;
import com.africinvest.erp.service.Deliverables.ISpreadsheetService;
import com.africinvest.erp.service.Workflow.ITeamWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.checklist.IChecklistInstanceService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.financialInstrument.IInstrumentInfoService;
import com.africinvest.erp.service.process.IDealProcessInstanceService;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.constraints.NotNull;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DealToolImpl implements IDealTool {

    private final IDealDetailsService dealDetailsService;
    private final IDealService dealService;
    private final IDealAiInsightService dealAiInsightService;
    private final IAccessRightsSpecificationService accessRightsSpecificationService;
    private final ICompanyDealService companyDealService;
    private final ITeamWorkflowService teamWorkflowService;
    private final IAuditService auditService;
    private final IDealProcessInstanceService dealProcessInstanceService;
    private final IInstrumentInfoService instrumentInfoService;
    private final IFeesService feesService;
    private final IDealWorkflowService dealWorkflowService;
    private final IChecklistInstanceService checklistInstanceService;
    private final IDealMetricsService dealMetricsService;
    private final ICompanyMeetingService companyMeetingService;
    private final ICompanyActionService companyActionService;
    private final IActivityService activityService;
    private final ISpreadsheetService spreadsheetService;
    private final DealMapper dealMapper;
    private final FicheESGMapper ficheESGMapper;
    private final ImpactDataMapper impactDataMapper;
    private final DocumentMapper documentMapper;
    private final CommitteeMapper committeeMapper;
    private final ProcessMapper processMapper;
    private final DealStakeholderMapper DealStakeholderMapper;
    private final ActivityMapper activityMapper;
    private final CompanyMapper companyMapper;
    private final CustomChecklistMapper customChecklistMapper;
    private final FollowUpMapper followUpMapper;
    private final PostMapper postMapper;
    private final PostRepository postRepository;
    private final MetricOperationMapper MetricOperationMapper ;
    private final CommitteeMeetingRepository committeeMeetingRepository;
    private final ICompanyService companyService ;
    private final ESGActionPlanRepository esgActionPlanRepository ;
    private final FollowUpRepository followUpRepository ;
    private final WorkflowInstanceRepository workflowInstanceRepository ;
    private final ChecklistDataRepository checklistDataRepository;
    private final DealCompanyMapper dealCompanyMapper ;
    private final IDealSearchTool dealSearchTool;
    @Autowired
    private ObjectMapper objectMapper;

    // ─────────────────────────────────────────────────────────────
    // HELPER: resolve principal
    // ─────────────────────────────────────────────────────────────
    @Deprecated
    private Principal getPrincipal() {
        return (Principal) SecurityContextHolder.getContext().getAuthentication();
    }



    // ─────────────────────────────────────────────────────────────
    // DEAL DETAILS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<DealDetailsModelDTO>> getDealDetails(@NotNull String dealName) {
        log.info("[MODEL TOOL] getDealDetails called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<DealDetailsModelDTO>> response= new ExplainableModelResponse<>();
        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response,List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null,null, matchedDealNames,null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.",null);
            return response;
        }
        List<DealDetailsModelDTO> results = deals.stream()
                .map(dealMapper::dealToDealDetailsModelDTO)
                .filter(Objects::nonNull)
                .toList();
        response.success(results,  " Found : " + deals.size() + " Deals.");
        log.debug("[MODEL TOOL] {} deals fetched", deals.size());
        return response;

    }

    /// TO BE REFACTORED
    @Override
    public List<DealDetailsDto> compareDealsByName(String dealNameA, String dealNameB) {
        log.info("compareDealsByName() called with dealNameA: '{}', dealNameB: '{}'", dealNameA, dealNameB);
        Principal principal = getPrincipal();
        List<Deal> dealsA = dealService.findAllDealsByName(dealNameA);
        List<Deal> dealsB = dealService.findAllDealsByName(dealNameB);
        if (dealsA == null || dealsA.isEmpty()) throw new IllegalArgumentException("Deal not found: " + dealNameA);
        if (dealsB == null || dealsB.isEmpty()) throw new IllegalArgumentException("Deal not found: " + dealNameB);
        return List.of(
                dealDetailsService.getDealDetails(dealsA.get(0).getId(), principal),
                dealDetailsService.getDealDetails(dealsB.get(0).getId(), principal)
        );
    }

    // ─────────────────────────────────────────────────────────────
    // DEAL HISTORY
    // ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowHistoryModelDTO>>> getDealHistoryByName(String dealName) {
        log.info("[MODEL TOOL] getDealHistoryByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowHistoryModelDTO>>> response= new ExplainableModelResponse<>();
        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response,List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null,null, matchedDealNames,null, null);
        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealHistoryByName returns empty list");
            response.noResults("No deals found.",null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowHistoryModelDTO>> dealHistories = dealService.getDealHistoriesByName(dealName);
        if (dealHistories.isEmpty()) {
            log.debug("[MODEL TOOL] getDealHistoryByName returns empty list");
            response.noResults("No Deals found.",null);
            return response;
        }
        response.success(dealHistories,  " Found : " + dealHistories.size() + " Deals.");
        log.debug("[MODEL TOOL] {} deals fetched", deals.size());
        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // AI INSIGHT
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, String>>> getDealAiInsightByName(String dealName) {

        log.info("[MODEL TOOL] getDealAiInsightByName called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, String>>> response= new ExplainableModelResponse<>();
        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response,List.of(dealName));
        if (matchedDealNames == null) return response;
        List<Deal> deals = dealService.getDealForModel(null,null, matchedDealNames,null, null);
        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealAiInsightByName returns empty list");
            response.noResults("No deals found.",null);
            return response;
        }
        Principal principal = getPrincipal();

        List<EntityResponseModelDTO<DealMiniModelDTO, String>> results = deals.stream()
                .map(deal -> {
                    DealMiniModelDTO contactModelDTO = dealMapper.dealToDealMiniModelDTO(deal);
                    String insight = dealAiInsightService.analyseDeal(deal.getId(), principal).getAnalysisContent();
                    return new EntityResponseModelDTO<>(contactModelDTO, insight);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Deals.");
        log.debug("[MODEL TOOL] {} deals fetched", deals.size());

        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // DEAL METRIC INFO
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealMetricInfoModelDTO>>> getDealMetricInfoByName(String dealName) {
        log.info("[MODEL TOOL] getDealMetricInfoByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealMetricInfoModelDTO>>> response= new ExplainableModelResponse<>();
        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response,List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null,null, matchedDealNames,null, null);
        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealMetricInfoByName returns empty list");
            response.noResults("No deals found.",null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, DealMetricInfoModelDTO>> results = deals.stream().map(deal -> {
            DealMiniModelDTO details = dealMapper.dealToDealMiniModelDTO(deal);
            DealMetricInfoModelDTO metric = MetricOperationMapper.dealToDealMetricInfoModelDTO(deal);
            return new EntityResponseModelDTO<>(details, metric);
        }).toList();
        response.success(results,  " Found : " + results.size() + " Deals.");
        return response;
    }

    // DEAL TEAM
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<TeamMemberModelDTO>>>> getDynamicDealTeamByName(String dealName) {
        log.info("[MODEL TOOL] getDynamicDealTeamByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<TeamMemberModelDTO>>>> response= new ExplainableModelResponse<>();
        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response,List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null,null, matchedDealNames,null, null);
        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDynamicDealTeamByName returns empty list");
            response.noResults("No deals found.",null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<TeamMemberModelDTO>>> results = deals.stream().map(deal -> {
            DealMiniModelDTO details = dealMapper.dealToDealMiniModelDTO(deal);
            List<TeamMemberModelDTO> team = teamWorkflowService.getDynamicDealTeamModelByDeal(deal.getId(), null);
            return new EntityResponseModelDTO<>(details, team);
        }).toList();
        response.success(results,  " Found : " + results.size() + " Deals.");
        log.debug("[MODEL TOOL] {} deals fetched", deals.size());
        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // DEAL TEAM REVISIONS
    // ─────────────────────────────────────────────────────────────
//    @Override
//    public List<EntityResponseModelDTO<DealMiniModelDTO, List<RevisionModelDTO>>> getDealTeamRevisionsByName(String dealName) {
//        log.info("getDealTeamRevisionsByName() called with dealName: '{}'", dealName);
//        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<RevisionModelDTO>>>> response= new ExplainableModelResponse<>();
//        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response,List.of(dealName));
//        if (matchedDealNames == null) return response;
//
//        List<Deal> deals = dealService.getDealForModel(null,null, matchedDealNames,null, null);
//
//        List<EntityResponseModelDTO<DealMiniModelDTO, List<RevisionModelDTO>>> results = new ArrayList<>();
//        deals.forEach(deal -> {
//            DealMiniModelDTO details = dealMapper.dealToDealMiniModelDTO(deal);
//            List<RevisionModelDTO> revisions = new ArrayList<>(auditService.getRevisionsPageByName(
//                    EntityAuditEnum.DynamicDealTeam.toString(),
//                    deal.getDynamicDealTeam().getId(), 1, 20
//            ).getResults());
//            results.add(new EntityResponseModelDTO<>(details, revisions));
//        });
//        return results;
//    }
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<RevisionModelDTO>>>> getDealTeamRevisionsByName(String dealName) {

        log.info("[MODEL TOOL] getDealTeamRevisionsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<RevisionModelDTO>>>> response =
                new ExplainableModelResponse<>();

        // Resolve possible deal names
        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) {
            return response;
        }

        // Fetch deals
        List<Deal> deals = dealService.getDealForModel(null,null, matchedDealNames,null,null);

        // No deals found
        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealTeamRevisionsByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        // Build response
        List<EntityResponseModelDTO<DealMiniModelDTO, List<RevisionModelDTO>>> results =
                deals.stream()
                        .map(deal -> {
                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);
                            List<RevisionModelDTO> revisions =
                                    new ArrayList<>(
                                            auditService.getRevisionsPageByName(
                                                    EntityAuditEnum.DynamicDealTeam.toString(),
                                                    deal.getDynamicDealTeam().getId(),
                                                    1,
                                                    20
                                            ).getResults()
                                    );
                            return new EntityResponseModelDTO<>(details, revisions);
                        })
                        .toList();

        response.success(results,"Found : " + results.size() + " Deals.");
        log.debug("[MODEL TOOL] {} deal team revisions fetched", results.size());
        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // STANDARD PROCESSES
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ProcessInstanceSummaryModelDTO>>>> getDealProcessesByName(@NotNull String dealName,@Nullable Boolean standard) {

        log.info("[MODEL TOOL] getDealProcessesByName called with dealName: '{}', and standard: {}", dealName, standard);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ProcessInstanceSummaryModelDTO>>>> response =
                new ExplainableModelResponse<>();

        // Resolve deal names
        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) {
            return response;
        }

        // Fetch deals
        List<Deal> deals = dealService.getDealForModel(
                null,
                null,
                matchedDealNames,
                null,
                null
        );

        // Handle no results
        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealProcessesByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        // Build result
        List<EntityResponseModelDTO<DealMiniModelDTO, List<ProcessInstanceSummaryModelDTO>>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            List<ProcessInstanceSummaryModelDTO> processes =
                                    dealProcessInstanceService
                                            .getProcessInstanceListModelByDealId(deal.getId(), null, standard);

                            return new EntityResponseModelDTO<>(details, processes);
                        })
                        .toList();

        response.success(
                results,
                "Found : " + results.size() + " Deals."
        );

        log.debug(
                "[MODEL TOOL] {} process results fetched",
                results.size()
        );

        return response;
    }


    // ─────────────────────────────────────────────────────────────
    // INSTRUMENTS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<InstrumentModelDTO>>>> getDealCompanyInstrumentsByName(String dealName) {

        log.info("[MODEL TOOL] getDealCompanyInstrumentsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<InstrumentModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealCompanyInstrumentsByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<InstrumentModelDTO>>> results =
                deals.stream()
                        .map(deal -> {
                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            Long companyId =
                                    companyDealService.getDealCompanyId(deal.getId());

                            List<InstrumentModelDTO> instruments =
                                    instrumentInfoService.getInstrumentInfoModelList(
                                            companyId,
                                            new SpecificationConfig("id", "DESC", "", "")
                                    );

                            return new EntityResponseModelDTO<>(details, instruments);
                        })
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        log.debug("[MODEL TOOL] {} instrument results fetched", results.size());

        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // FEES
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<FeesModelDTO>>>> getDealFeesByName(String dealName) {

        log.info("[MODEL TOOL] getDealFeesByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<FeesModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealFeesByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<FeesModelDTO>>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            FeesFilterDto filter = new FeesFilterDto();
                            filter.setDealId(deal.getId());

                            List<FeesModelDTO> fees =
                                    (List<FeesModelDTO>) feesService.getFeesPageModel(
                                            filter,
                                            PageRequest.of(0, 200),
                                            new SpecificationConfig("creationDate", "DESC", "", ""),
                                            0
                                    ).getResults();

                            return new EntityResponseModelDTO<>(
                                    details,
                                   fees
                            );
                        })
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        log.debug("[MODEL TOOL] {} fee results fetched", results.size());

        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // METRICS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, String>>> getDealMetricsByName(
            String dealName,
            String category
    ) {

        log.info(
                "[MODEL TOOL] getDealMetricsByName called with dealName: '{}', category: '{}'",
                dealName,
                category
        );

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, String>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealMetricsByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        Principal principal = getPrincipal();

        List<EntityResponseModelDTO<DealMiniModelDTO, String>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            String metrics =
                                    getSingleDealMetrics(
                                            deal.getId(),
                                            category,
                                            principal
                                    );

                            return new EntityResponseModelDTO<>(details, metrics);
                        })
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        log.debug("[MODEL TOOL] {} metric results fetched", results.size());

        return response;
    }

    private String getSingleDealMetrics(Long dealId, String category, Principal principal) {
        try {
            DealCompanyOverviewDto overview = companyDealService.getDealCompanyOverview(dealId, null, principal);
            Long companyId = overview.getCompanyProfile().getCompany().getId();
            DealMetricInfoDto dealMetricInfo = dealService.getDealMetricInfo(dealId);

            /// it is hardcoded
            List<String> categoriesToFetch = (category == null || category.isBlank() || category.equalsIgnoreCase("all"))
                    ? List.of("Financial", "Impact Data", "Operating Metrics", "Risk")
                    : List.of(category);

            Map<String, Object> result = new LinkedHashMap<>();
            for (String cat : categoriesToFetch) {
                try {
                    MetricFilterDto filter = dealMetricsService.getFilterParameters(companyId, cat);
                    filter.setDealMetricInfo(dealMetricInfo);
                    filter.setScenario(new HashSet<>());

                    DealMetrics metrics = dealMetricsService.getMetricsByCompany(companyId, cat, filter, QuestAppTypeEnum.ERP);
                    List<String> identifiers = metrics.getSortedIdentifiers();
                    if (identifiers == null || identifiers.isEmpty()) {
                        identifiers = metrics.getExcelLikeData() != null
                                ? new ArrayList<>(metrics.getExcelLikeData().keySet())
                                : List.of();
                    }

                    Map<String, List<MetricValueModelDto>> simplified = new LinkedHashMap<>();
                    if (metrics.getExcelLikeData() != null) {
                        metrics.getExcelLikeData().forEach((identifier, metricList) -> {
                            List<MetricValueModelDto> nonNull = metricList.stream()
                                    .filter(m -> m.getValue() != null)
                                    .map(m -> processMapper.metricValueDtoToMetricValueModelDto(m))
                                    .collect(Collectors.toList());
                            if (!nonNull.isEmpty()) simplified.put(identifier, nonNull);
                        });
                    }

                    Map<String, Object> categoryOutput = new LinkedHashMap<>();
                    categoryOutput.put("years", identifiers);
                    categoryOutput.put("currency", resolveCurrency(dealMetricInfo));
                    categoryOutput.put("metrics", simplified);
                    result.put(cat, categoryOutput);
                } catch (Exception e) {
                    log.warn("Failed to fetch category '{}': {}", cat, e.getMessage());
                }
            }

            String json = categoriesToFetch.size() == 1
                    ? objectMapper.writeValueAsString(result.get(categoriesToFetch.get(0)))
                    : objectMapper.writeValueAsString(result);
            log.info("Metrics JSON length: {}", json.length());
            return json;

        } catch (CompanyNotFoundException | DealNotFoundException | UserNotFoundException e) {
            log.error("Known exception: {}", e.getMessage(), e);
            return null;
        } catch (Exception e) {
            log.error("Unexpected exception: {}", e.getMessage(), e);
            return null;
        }
    }

    private String resolveCurrency(DealMetricInfoDto dealMetricInfo) {
        if (dealMetricInfo == null) return "N/A";
        if (dealMetricInfo.getDealCurrency() != null) return dealMetricInfo.getDealCurrency().getName();
        if (dealMetricInfo.getCompanyCurrency() != null) return dealMetricInfo.getCompanyCurrency().getName();
        if (dealMetricInfo.getFirstFundCurrency() != null) return dealMetricInfo.getFirstFundCurrency().getName();
        return "N/A";
    }
    // ─────────────────────────────────────────────────────────────
    // ESG FICHE
    // ─────────────────────────────────────────────────────────────
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, FicheESGModelDTO>>> getDealEsgFicheByName(String dealName) {

        log.info("[MODEL TOOL] getDealEsgFicheByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, FicheESGModelDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealEsgFicheByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, FicheESGModelDTO>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            FicheESGModelDTO esgData =
                                    getSingleDealEsg(deal);

                            return esgData != null
                                    ? new EntityResponseModelDTO<>(details, esgData)
                                    : null;
                        })
                        .filter(Objects::nonNull)
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        return response;
    }

    private FicheESGModelDTO getSingleDealEsg(Deal deal) {
        try {
            FicheESG ficheESG = deal.getCompany().getFicheESG();
            if (ficheESG == null) return null;
            return ficheESGMapper.toFicheESGModelDto(ficheESG, deal);
        } catch (Exception e) {
            log.error("ESG fiche not found for dealId: '{}', error: {}", deal.getId(), e.getMessage());
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // IMPACT DATA
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ImpactDataModelDTO>>>> getDealImpactDataByName(String dealName) {

        log.info("[MODEL TOOL] getDealImpactDataByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ImpactDataModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealImpactDataByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<ImpactDataModelDTO>>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            List<ImpactDataModelDTO> impacts =
                                    getSingleDealImpact(deal);

                            return new EntityResponseModelDTO<>(details, impacts);
                        })
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        return response;
    }

    private List<ImpactDataModelDTO> getSingleDealImpact(Deal deal) {
        try {
            return deal.getCompany().getImpacts().stream()
                    .map(impactDataMapper::toImpactDataModelDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Impact data not found for dealId: '{}', error: {}", deal.getId(), e.getMessage());
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // DOCUMENTS
    // ─────────────────────────────────────────────────────────────
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>>> getDealDocumentsByName(
            String dealName,
            String documentType
    ) {

        log.info(
                "[MODEL TOOL] getDealDocumentsByName called with dealName: '{}', documentType: '{}'",
                dealName,
                documentType
        );

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealDocumentsByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            List<DocumentModelDTO> documents =
                                    getSingleDealDocuments(deal, documentType);

                            return new EntityResponseModelDTO<>(details, documents);
                        })
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        return response;
    }
    private List<DocumentModelDTO> getSingleDealDocuments(Deal deal, String documentType) {
        try {
            boolean isEsg = "ESG".equalsIgnoreCase(documentType);
            List<Document> documents = deal.getCompany().getDocuments().stream()
                    .filter(doc -> !isEsg || (doc.getDocumentSource() != null
                            && "ESG.DOCUMENTS".equals(doc.getDocumentSource().getSectionName())))
                    .collect(Collectors.toList());
            return documentMapper.documentListToDocumentModelDtoList(documents);
        } catch (Exception e) {
            log.error("Failed to fetch documents for dealId: '{}', error: {}", deal.getId(), e.getMessage());
            return null;
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>>> getDealShareholdersDocumentsByName(String dealName) {

        log.info("[MODEL TOOL] getDealShareholdersDocumentsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealShareholdersDocumentsByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            List<DocumentModelDTO> documents =
                                    getSingleDealShareholdersDocuments(deal);

                            return new EntityResponseModelDTO<>(details, documents);
                        })
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        return response;
    }

    private List<DocumentModelDTO> getSingleDealShareholdersDocuments(Deal deal) {
        try {
            return documentMapper.documentListToDocumentModelDtoList(
                    deal.getCompany().getShareholdingDocuments());
        } catch (Exception e) {
            log.error("Failed to fetch shareholders documents for dealId: '{}', error: {}", deal.getId(), e.getMessage());
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // COMMITTEE
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<CommitteeMeetingModelDTO>>>> getDealCommitteePageByName(String dealName) {

        log.info("[MODEL TOOL] getDealCommitteePageByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<CommitteeMeetingModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames =
                dealSearchTool.resolveDealNames(response, List.of(dealName));

        if (matchedDealNames == null) return response;

        List<Deal> deals =
                dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealCommitteePageByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<CommitteeMeetingModelDTO>>> results =
                deals.stream()
                        .map(deal -> {

                            DealMiniModelDTO details =
                                    dealMapper.dealToDealMiniModelDTO(deal);

                            List<CommitteeMeetingModelDTO> committee =
                                    getSingleDealCommittee(deal.getId());

                            return new EntityResponseModelDTO<>(details, committee);
                        })
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        return response;
    }

    private List<CommitteeMeetingModelDTO> getSingleDealCommittee(Long dealId) {
        try {
            List<CommitteeMeeting> meetings = committeeMeetingRepository.findAllByDealId(dealId);
            if (meetings == null) return List.of();
            return committeeMapper.committeeMeetingListToCommitteeMeetingModelDtoList(meetings);
        } catch (Exception e) {
            log.error("Failed to fetch committee for dealId: '{}', error: {}", dealId, e.getMessage());
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // CO-INVESTORS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, Set<CoInvestorModelDTO>>>> getDealPotentialCoInvestorsByName(String dealName) {

        log.info("[MODEL TOOL] getDealPotentialCoInvestorsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, Set<CoInvestorModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            log.debug("[MODEL TOOL] getDealPotentialCoInvestorsByName returned no deals");
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, Set<CoInvestorModelDTO>>> results =
                deals.stream().map(deal -> {

                    DealMiniModelDTO details = dealMapper.dealToDealMiniModelDTO(deal);

                    Set<CoInvestorModelDTO> coInvestors =
                            companyMapper.coInvestorSetToCoInvestorModelDtoSet(deal.getCompany().getCoInvestors());

                    return new EntityResponseModelDTO<>(details, coInvestors);
                }).toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        log.debug("[MODEL TOOL] {} deal potential co-investors fetched", results.size());

        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // RELATED DEALS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, RelatedDealsModelDTO>>> getDealRelatedDealsByName(String dealName) {

        log.info("[MODEL TOOL] getDealRelatedDealsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, RelatedDealsModelDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, RelatedDealsModelDTO>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                companyDealService.getRelatedDealsModel(deal)
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        log.debug("[MODEL TOOL] {} related deals fetched", results.size());

        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // STAKEHOLDERS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<StakeholdersByRoleModelDTO>>>> getDealStakeholdersByName(String dealName) {

        log.info("[MODEL TOOL] getDealStakeholdersByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<StakeholdersByRoleModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<StakeholdersByRoleModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getSingleDealStakeholders(deal)
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");

        log.debug("[MODEL TOOL] {} stakeholders fetched", results.size());

        return response;
    }

    private List<StakeholdersByRoleModelDTO> getSingleDealStakeholders(Deal deal) {
        try {
            Map<String, List<StakeholderModelDTO>> groupedByRole = deal.getStakeholders().stream()
                    .map(DealStakeholderMapper::stakeholderToStakeholderModelDto)
                    .collect(Collectors.groupingBy(s -> s.getRole() != null ? s.getRole() : "Unknown"));

            return groupedByRole.entrySet().stream()
                    .map(entry -> {
                        StakeholdersByRoleModelDTO dto = new StakeholdersByRoleModelDTO();
                        dto.setRole(entry.getKey());
                        dto.setStakeholders(entry.getValue());
                        return dto;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Failed to fetch stakeholders for dealId: '{}', error: {}", deal.getId(), e.getMessage());
            return null;
        }
    }
    // ─────────────────────────────────────────────────────────────
    // WORKFLOW DETAILS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowDetailsWrapperModelDTO>>> getDealWorkflowDetailsByName(String dealName) {

        log.info("[MODEL TOOL] getDealWorkflowDetailsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowDetailsWrapperModelDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowDetailsWrapperModelDTO>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                dealWorkflowService.getWorkflowDetails(deal.getId())
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }
    // ─────────────────────────────────────────────────────────────
    // MEETINGS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<MeetingModelDTO>>>> getDealProfileMeetingsByName(String dealName) {

        log.info("[MODEL TOOL] getDealProfileMeetingsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<MeetingModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<MeetingModelDTO>>> results =
                deals.stream().map(deal -> {
                    List<MeetingModelDTO> meetings;
                    try {
                        meetings = companyMeetingService.getCompanyMeetingsModel(deal.getId());
                    } catch (DealNotFoundException | CompanyNotFoundException e) {
                        meetings = List.of();
                    }

                    return new EntityResponseModelDTO<>(
                            dealMapper.dealToDealMiniModelDTO(deal),
                            meetings
                    );
                }).toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }
    // ─────────────────────────────────────────────────────────────
    // ACTIONS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ActionModelDTO>>>> getDealActionsByName(String dealName) {

        log.info("[MODEL TOOL] getDealActionsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ActionModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<ActionModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getDealActions(deal.getId())
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    private List<ActionModelDTO> getDealActions(Long dealId) {
        List<Action> actions = companyActionService.getRawActionsByEntity(dealId, true);
        return actions == null ? List.of() : companyMapper.actionsToActionModelDtoList(actions);
    }

    // ─────────────────────────────────────────────────────────────
    // ACTIVITIES
    // ─────────────────────────────────────────────────────────────
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ActivityDealModelDTO>>>> getDealActivitiesByName(String dealName) {

        log.info("[MODEL TOOL] getDealActivitiesByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ActivityDealModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<ActivityDealModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getDealActivities(deal.getId(), deal.getDealName())
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    private List<ActivityDealModelDTO> getDealActivities(Long dealId, String dealName) {
        Long companyId = companyDealService.getDealCompanyId(dealId);
        ActivityFilterDto filter = new ActivityFilterDto();
        filter.setRelatedTo(List.of(new AfricinvestEntityDto(companyId, dealName, AfricinvestEntityEnumType.COMPANY)));

        List<Activity> activities = activityService.getRawActivities(filter);
        return activities == null ? List.of() : activityMapper.activitiesToActivityModelDtoList(activities);
    }

    // ─────────────────────────────────────────────────────────────
    // SHAREHOLDING
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, ShareholdingModelDTO>>> getDealShareholdingByName(String dealName) {

        log.info("[MODEL TOOL] getDealShareholdingByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, ShareholdingModelDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, ShareholdingModelDTO>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getDealShareholding(deal)
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    private ShareholdingModelDTO getDealShareholding(Deal deal) {
        Company company = deal.getCompany();
        ShareholdingStatsModelDTO stats = null;
        if (company.getShareholdingStats() != null) {
            stats = companyMapper.shareholdingStatsToShareholdingStatsModelDTO(company.getShareholdingStats());
        }

        List<ShareholderModelDTO> shareholders = companyMapper
                .shareholdingsToShareholderModelDtoList(
                        new ArrayList<>(company.getShareholdings()));

        return new ShareholdingModelDTO(stats, shareholders);
    }

    // ─────────────────────────────────────────────────────────────
    // AFFILIATES
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<AffiliateDealModelDTO>>>> getDealAffiliatesByName(String dealName) {

        log.info("[MODEL TOOL] getDealAffiliatesByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<AffiliateDealModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);
        if (deals.isEmpty()) return response.noResults("No deals found.", null);

        List<EntityResponseModelDTO<DealMiniModelDTO, List<AffiliateDealModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getDealAffiliates(deal.getId())
                        ))
                        .toList();

        return response.success(results, "Found: " + results.size() + " deals.");
    }

    private List<AffiliateDealModelDTO> getDealAffiliates(Long dealId) {
            Company company = companyService.findCompanyByEntityIdAndRevisionId(true, dealId, null);
            if (company == null) return List.of();
            return companyMapper.affiliatesToAffiliateModelDtoList(new ArrayList<>(company.getAffiliates()));
    }

    // ─────────────────────────────────────────────────────────────
    // GOVERNANCE
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, GovernanceViewModelDTO>>> getDealGovernanceByName(String dealName) {

        log.info("[MODEL TOOL] getDealGovernanceByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, GovernanceViewModelDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);
        if (deals.isEmpty()) return response.noResults("No deals found.", null);

        List<EntityResponseModelDTO<DealMiniModelDTO, GovernanceViewModelDTO>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getDealGovernance(deal)
                        ))
                        .toList();

        return response.success(results, "Found: " + results.size() + " deals.");
    }

    private GovernanceViewModelDTO getDealGovernance(Deal deal) {
            Company company = companyService.findCompanyByEntityIdAndRevisionId(true, deal.getId(), null);
            if (company == null) return null;
            return companyMapper.companyToGovernanceViewModelDto(company);
    }

    // ─────────────────────────────────────────────────────────────
    // COMPANY OVERVIEW
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealProfileOverviewDataDTO>>> getDealProfileCompanyOverviewByName(String dealName) {

        log.info("[MODEL TOOL] getDealProfileCompanyOverviewByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealProfileOverviewDataDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);
        if (deals.isEmpty()) return response.noResults("No deals found.", null);

        List<EntityResponseModelDTO<DealMiniModelDTO, DealProfileOverviewDataDTO>> results =
                deals.stream()
                        .map(deal -> {
                            DealCompanyOverviewModelDTO overview = dealMapper.dealToDealCompanyOverviewModelDto(deal);
                            OverviewCompanyProfileModelDTO profile = deal.getCompany() != null
                                    ? companyMapper.companyToOverviewCompanyProfileModelDto(deal.getCompany())
                                    : null;

                            return new EntityResponseModelDTO<>(
                                    dealMapper.dealToDealMiniModelDTO(deal),
                                    new DealProfileOverviewDataDTO(overview, profile)
                            );
                        })
                        .toList();

        return response.success(results, "Found: " + results.size() + " deals.");
    }

    // ─────────────────────────────────────────────────────────────
    // MAIN TERMS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, OverviewMainTermsModelDTO>>> getDealMainTermsByName(String dealName) {

        log.info("[MODEL TOOL] getDealMainTermsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, OverviewMainTermsModelDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);
        if (deals.isEmpty()) return response.noResults("No deals found.", null);

        List<EntityResponseModelDTO<DealMiniModelDTO, OverviewMainTermsModelDTO>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                dealMapper.dealToOverviewMainTermsModelDto(deal)
                        ))
                        .toList();

        return response.success(results, "Found: " + results.size() + " deals.");
    }

    // ─────────────────────────────────────────────────────────────
    // FINANCIAL STRUCTURE
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, OverviewIcApprovalModelDTO>>> getDealFinancialStructureByName(String dealName) {

        log.info("[MODEL TOOL] getDealFinancialStructureByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, OverviewIcApprovalModelDTO>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);
        if (deals.isEmpty()) return response.noResults("No deals found.", null);

        List<EntityResponseModelDTO<DealMiniModelDTO, OverviewIcApprovalModelDTO>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                dealMapper.dealToOverviewIcApprovalModelDto(deal)
                        ))
                        .toList();

        return response.success(results, "Found: " + results.size() + " deals.");
    }

    // ─────────────────────────────────────────────────────────────
    // INVESTMENT TIMELINE
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<InvestmentTimelineDTO>>>> getDealInvestmentTimelineByName(String dealName) {

        log.info("[MODEL TOOL] getDealInvestmentTimelineByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<InvestmentTimelineDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<InvestmentTimelineDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                dealCompanyMapper.companyToInvestmentTimelineDto(deal.getCompany())
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    // ─────────────────────────────────────────────────────────────
    // VALUE CREATION PLAN
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ESGActionPlanModelDTO>>>> getDealValueCreationPlanByName(String dealName, String category) {

        log.info("[MODEL TOOL] getDealValueCreationPlanByName called with dealName: '{}', category: '{}'", dealName, category);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ESGActionPlanModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<ESGActionPlanModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getDealValueCreationPlans(deal, category)
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    private List<ESGActionPlanModelDTO> getDealValueCreationPlans(Deal deal, String category) {
        if (deal.getCompany() == null) return List.of();
        List<ESGActionPlan> plans = esgActionPlanRepository.findByCompanyId(deal.getCompany().getId());
        if (plans == null) return List.of();

        if ("ESG".equalsIgnoreCase(category)) {
            plans = plans.stream()
                    .filter(p -> p.getActionPlanCategory() != null
                            && "ESG".equalsIgnoreCase(p.getActionPlanCategory().getValue()))
                    .toList();
        }

        return companyMapper.esgActionPlansToESGActionPlanModelDtoList(plans);
    }

    // ─────────────────────────────────────────────────────────────
    // CHECKLISTS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ChecklistDetailModelDTO>>>> getDealChecklistsByName(String dealName) {

        log.info("[MODEL TOOL] getDealChecklistsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ChecklistDetailModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<ChecklistDetailModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getSingleDealChecklists(deal.getId())
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    private List<ChecklistDetailModelDTO> getSingleDealChecklists(Long dealId) {
        Deal deal = dealService.findDealFromRepository(dealId, null);

        Long workflowInstanceId = deal.getDynamicLifeCycle()
                .getWorkflowInstance()
                .getId();

        WorkflowInstance workflowInstance = workflowInstanceRepository.findById(workflowInstanceId)
                .orElseThrow(() -> new EntityNotFoundException("WorkflowInstance not found: " + workflowInstanceId));

        LinkedHashSet<ChecklistInstance> instances = workflowInstance.getChecklists().stream()
                .map(ChecklistData::getChecklistInstance)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        WorkflowDefinition workflowDefinition = workflowInstance.getDynamicLifeCycle().getWorkflowDefinition();
        instances.addAll(checklistInstanceService.getWorkflowDefinitionChecklistInstances(workflowDefinition));

        return instances.stream()
                .map(instance -> toChecklistDetailModelDTO(instance, workflowInstanceId))
                .toList();
    }

    private ChecklistDetailModelDTO toChecklistDetailModelDTO(ChecklistInstance instance, Long workflowInstanceId) {
        var summary = customChecklistMapper.ChecklistInstanceToBriefChecklistInstanceSummaryModelDto(instance);

        ChecklistDetailModelDTO detail = new ChecklistDetailModelDTO();
        detail.setChecklistName(summary.getChecklistName());
        detail.setChecklistDescription(summary.getChecklistDescription());
        detail.setChecklistActive(summary.getChecklistActive());

        checklistDataRepository.findByWorkflowInstanceIdAndChecklistInstanceId(workflowInstanceId, instance.getId())
                .ifPresent(checklistData -> {
                    detail.setSubmissionTime(checklistData.getSubmissionTime());
                    detail.setSections(ChecklistSubmissionParser.parse(
                            instance.getDefinition(),
                            checklistData.getSubmission()
                    ));
                });

        if (detail.getSections() == null) {
            detail.setSections(ChecklistSubmissionParser.parse(instance.getDefinition(), "{}"));
        }

        return detail;
    }

    // ─────────────────────────────────────────────────────────────
    // FOLLOW-UPS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<FollowUpSummaryModelDTO>>>> getDealFollowUpsByName(String dealName) {

        log.info("[MODEL TOOL] getDealFollowUpsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<FollowUpSummaryModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        List<EntityResponseModelDTO<DealMiniModelDTO, List<FollowUpSummaryModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getSingleDealFollowUpSummaries(deal.getId())
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    private List<FollowUpSummaryModelDTO> getSingleDealFollowUpSummaries(Long dealId) {
        Long companyId = companyDealService.getDealCompanyId(dealId);

        Page<FollowUp> page = followUpRepository.findAll(
                Specification.where(new EntitySpecification<>(
                        new FollowUpSpecification(companyId, null),
                        new SpecificationConfig("id", "DESC", "", "")
                )),
                PageRequest.of(0, 200)
        );

        return followUpMapper.FollowUpListToFollowUpSummaryModelListDto(page.getContent());
    }

    // ─────────────────────────────────────────────────────────────
    // FORUM POSTS
    // ─────────────────────────────────────────────────────────────
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<PostModelDTO>>>> getDealForumPostsByName(String dealName) {

        log.info("[MODEL TOOL] getDealForumPostsByName called with dealName: '{}'", dealName);

        ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<PostModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matchedDealNames = dealSearchTool.resolveDealNames(response, List.of(dealName));
        if (matchedDealNames == null) return response;

        List<Deal> deals = dealService.getDealForModel(null, null, matchedDealNames, null, null);

        if (deals.isEmpty()) {
            response.noResults("No deals found.", null);
            return response;
        }

        Principal principal = getPrincipal();

        List<EntityResponseModelDTO<DealMiniModelDTO, List<PostModelDTO>>> results =
                deals.stream()
                        .map(deal -> new EntityResponseModelDTO<>(
                                dealMapper.dealToDealMiniModelDTO(deal),
                                getSingleDealForumPosts(deal.getId(), principal)
                        ))
                        .toList();

        response.success(results, "Found : " + results.size() + " Deals.");
        return response;
    }

    private List<PostModelDTO> getSingleDealForumPosts(Long dealId, Principal principal) {
        SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");
        specificationConfig.setSearchFields(Arrays.asList("content", "title"));
        Specification<Post> specification = Specification.where(
                new EntitySpecification<>(new PostSpecification(dealId, null), specificationConfig));
        specification = specification.and(accessRightsSpecificationService.getPostSpecification());
        List<Post> posts = postRepository.findAll(specification);
        return postMapper.postListToPostModelDtoList(posts);
    }


}