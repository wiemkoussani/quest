package com.africinvest.erp.agentic.tool.portfolioTool;

import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.portfolio.*;
import com.africinvest.erp.agentic.tool.dealTool.IDealTool;
import com.africinvest.erp.converters.mappers.DealMapper;
import com.africinvest.erp.converters.mappers.ImpactDataMapper;
import com.africinvest.erp.converters.mappers.PortfolioMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyNameDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import com.africinvest.erp.service.Audit.IAuditService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.impl.Fund.PortfolioSpecificationProvider;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PortfolioToolImpl implements IPortfolioTool {

    private final IPortfolioService portfolioService;
    private final IPortfolioSearchTool portfolioSearchTool;
    private final PortfolioMapper portfolioMapper;
    private final DealMapper dealMapper;
    private final ImpactDataMapper impactDataMapper;
    private final IAuditService auditService;
    private final IDealTool dealTool;
    private final DealRepository dealRepository;
    private final ICompanyService companyService;
    private final CompanyRepository companyRepository;
    private final PortfolioSpecificationProvider portfolioSpecificationProvider;
    private final IAccessRightsSpecificationService accessRightsSpecificationService;
    // ── HELPER ───────────────────────────────────────────────────────────────

    /**
     * Resolves the deal name, validates it is an active portfolio deal,
     * and returns the Deal. Sets error on response and returns null on failure.
     */
    private Deal resolveAndValidate(ExplainableModelResponse<?> response, String dealName) {
        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return null;

        Deal deal = portfolioService.resolvePortfolioDealByName(matched.get(0));
        if (deal == null) {
            response.noResults("No portfolio deal found for: " + dealName, null);
            return null;
        }
        return deal;
    }
    private List<Deal> filterAccessiblePortfolioDeals(List<Deal> deals, boolean requireInPortfolio) {
        if (deals == null || deals.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> dealIds = deals.stream().map(Deal::getId).collect(Collectors.toSet());
        if (dealIds.isEmpty()) {
            return new ArrayList<>();
        }


        AccessRightsDealSpecification accessRightsDealSpecification = accessRightsSpecificationService.getDealSpecification(
                PrivilegeLevelsConstants.LIST_ACCESS);


        Specification<Deal> specification = (root, query, builder) -> root.get("id").in(dealIds);
        specification = specification.and(accessRightsDealSpecification);


        if (requireInPortfolio) {
            InPortfolioDealSpecification inPortfolioDealSpecification = portfolioSpecificationProvider.getInPortfolioDealSpecification(
                    new DealPortfolioFilterDto(), "false", "all", new SpecificationConfig());
            specification = specification.and((root, query, builder) ->
                    inPortfolioDealSpecification.toCustomPredicate(root, query, builder));
        }


        return dealRepository.findAll(specification);
    }


    public Deal resolveDealEntityByCompanyName(String companyName) {
        log.info("[resolveDealEntityByCompanyName] START companyName={}", companyName);
        try {
            if (companyName == null || companyName.isBlank()) {
                log.info("[resolveDealEntityByCompanyName] null or blank");
                return null;
            }
        } catch (Exception e) {
            log.warn("[resolveDealEntityByCompanyName] exception for companyName={}: {}", companyName, e.getMessage(), e);
            return null;
        }
        try {
            List<CompanyNameDto> companies = companyService.getCompanyByName(companyName);
            log.info("[resolveDealEntityByCompanyName] companyName={} companiesFound={}", companyName, companies.size());
            if (companies.isEmpty()) return null;
            CompanyNameDto company = companies.get(0);
            log.info("[resolveDealEntityByCompanyName] resolved company id={} name={}", company.getId(), company.getName());
            try {
                List<Deal> deals = dealRepository.findDealByCompanyId(company.getId());
                log.info("[resolveDealEntityByCompanyName] dealsFoundByCompanyId={}", deals.size());
                for (Deal d : deals) {
                    log.info("[resolveDealEntityByCompanyName]   deal id={} shortName={} disabled={}", d.getId(), d.getDealShortName(), d.isDisabled());
                }
                List<Deal> accessible = filterAccessiblePortfolioDeals(deals, true);
                log.info("[resolveDealEntityByCompanyName] accessiblePortfolioDeals={}", accessible.size());
                return accessible.isEmpty() ? null : accessible.get(0);
            } catch (Exception e) {
                log.warn("[resolveDealEntityByCompanyName] deal/portfolio exception for company={} id={}: {}", company.getName(), company.getId(), e.getMessage(), e);
                return null;
            }
        } catch (Exception e) {
            log.info("[resolveDealEntityByCompanyName] company lookup failed via name, trying word search: companyName={}", companyName);
            try {
                List<Company> companies = companyRepository.findByWordSearch(companyName);
                log.info("[resolveDealEntityByCompanyName] wordSearch found {} companies", companies.size());
                if (!companies.isEmpty()) {
                    Company c = companies.get(0);
                    log.info("[resolveDealEntityByCompanyName] resolved via word search: id={} name={} shortName={}", c.getId(), c.getName(), c.getShortName());
                    List<Deal> deals = dealRepository.findDealByCompanyId(c.getId());
                    log.info("[resolveDealEntityByCompanyName] dealsFoundByCompanyId={}", deals.size());
                    for (Deal d : deals) {
                        log.info("[resolveDealEntityByCompanyName]   deal id={} shortName={} disabled={}", d.getId(), d.getDealShortName(), d.isDisabled());
                    }
                    List<Deal> accessible = filterAccessiblePortfolioDeals(deals, true);
                    log.info("[resolveDealEntityByCompanyName] accessiblePortfolioDeals={}", accessible.size());
                    return accessible.isEmpty() ? null : accessible.get(0);
                }
                log.info("[resolveDealEntityByCompanyName] word search also failed for: {}", companyName);
            } catch (Exception ex) {
                log.warn("[resolveDealEntityByCompanyName] word search exception for companyName={}: {}", companyName, ex.getMessage(), ex);
            }
            return null;
        }
    }




    public Object getMetricsByCompanyAndDeal(Long companyId, Long dealId, String category) {
        try {
            Deal deal = dealRepository.findById(dealId).orElse(null);
            if (deal == null) return null;
            return dealTool.getDealMetricsByName(deal.getDealShortName(), category);
        } catch (Exception e) {
            return null;
        }
    }

    // ── DEAL NAMES ───────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<String>> getPortfolioDealNames() {
        log.info("[MODEL TOOL] getPortfolioDealNames called");
        ExplainableModelResponse<List<String>> response = new ExplainableModelResponse<>();
        List<String> names = portfolioService.getAllPortfolioDealNamesForModel();
        if (names.isEmpty()) {
            response.noResults("No portfolio deals found.", null);
            return response;
        }
        response.success(names, "Found: " + names.size() + " portfolio deal(s).");
        return response;
    }

    // ── PERFORMANCE ──────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioPerformanceMetricsDto>> getPortfolioPerformanceKPIs(String dealName) {
        log.info("[MODEL TOOL] getPortfolioPerformanceKPIs called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioPerformanceMetricsDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        try {
            Deal deal = portfolioService.resolvePortfolioDealByName(matched.get(0));
            if (deal == null) {
                response.noResults("No portfolio deal found for: " + dealName, null);
                return response;
            }

            List<DealPortfolioWithPerformanceSimulationDto> allDeals =
                    portfolioService.findPortfolioByFilterWithMetrics(
                            new com.africinvest.erp.dto.deal.DealPortfolioFilterDto(), 1, new Date());

            List<PortfolioPerformanceMetricsDto> results = allDeals.stream()
                    .filter(d -> d.getId().equals(deal.getId()))
                    .map(d -> portfolioMapper.portfolioPerformanceSimulationToPortfolioPerformanceMetricsDto(
                            d.getPortfolioSimulation()))
                    .collect(Collectors.toList());

            if (results.isEmpty()) {
                response.noResults("No performance data found for: " + dealName, null);
                return response;
            }
            response.success(results, "Found performance KPIs for: " + matched.get(0));
        } catch (Exception e) {
            log.error("[MODEL TOOL] getPortfolioPerformanceKPIs failed", e);
            response.error("Error retrieving performance KPIs.", null);
        }
        return response;
    }

    // ── TRANSACTIONS ─────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioTransactionSlimDto>> getDealPortfolioTransactions(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioTransactions called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioTransactionSlimDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<PortfolioTransactionSlimDto> results = portfolioService.getDealPortfolioTransactions(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No transactions found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " transaction(s) for: " + matched.get(0));
        return response;
    }

    // ── VALUATION ────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioTransactionSlimDto>> getDealPortfolioValuation(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioValuation called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioTransactionSlimDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<PortfolioTransactionSlimDto> results = portfolioService.getDealPortfolioValuation(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No valuation data found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " valuation entry(ies) for: " + matched.get(0));
        return response;
    }

    // ── POSITION ─────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<PortfolioPositionSlimDto> getDealPortfolioPosition(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioPosition called with dealName: '{}'", dealName);
        ExplainableModelResponse<PortfolioPositionSlimDto> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        PortfolioPositionSlimDto result = portfolioService.getDealPortfolioPosition(matched.get(0));
        if (result == null) {
            response.noResults("No position data found for: " + dealName, null);
            return response;
        }
        response.success(result, "Found position data for: " + matched.get(0));
        return response;
    }

    // ── LOANS ────────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioLoanSlimDto>> getDealPortfolioLoans(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioLoans called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioLoanSlimDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<PortfolioLoanSlimDto> results = portfolioService.getDealPortfolioLoans(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No loans found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " loan(s) for: " + matched.get(0));
        return response;
    }

    // ── TEAM ─────────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<TeamMemberModelDTO>> getDealPortfolioTeam(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioTeam called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<TeamMemberModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<TeamMemberModelDTO> results = portfolioService.getPortfolioDealTeam(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No team data found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " team member(s) for: " + matched.get(0));
        return response;
    }

    // ── PROCESSES ────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<ProcessInstanceSummaryModelDTO>> getDealPortfolioProcesses(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioProcesses called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<ProcessInstanceSummaryModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<ProcessInstanceSummaryModelDTO> results = portfolioService.getPortfolioDealProcesses(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No process data found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " process(es) for: " + matched.get(0));
        return response;
    }

    // ── FEES ─────────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<FeesModelDTO>> getDealPortfolioFees(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioFees called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<FeesModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<FeesModelDTO> results = portfolioService.getPortfolioDealFees(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No fees found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " fee(s) for: " + matched.get(0));
        return response;
    }

    // ── INSTRUMENTS ──────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<InstrumentModelDTO>> getDealPortfolioInstruments(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioInstruments called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<InstrumentModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<InstrumentModelDTO> results = portfolioService.getPortfolioDealInstruments(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No instruments found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " instrument(s) for: " + matched.get(0));
        return response;
    }

    // ── COMMITTEE ────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<CommitteeMeetingModelDTO>> getDealPortfolioCommittee(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioCommittee called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<CommitteeMeetingModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<CommitteeMeetingModelDTO> results = portfolioService.getPortfolioDealCommittee(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No committee meetings found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " committee meeting(s) for: " + matched.get(0));
        return response;
    }

    // ── ESG ──────────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<FicheESGModelDTO> getDealPortfolioEsg(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioEsg called with dealName: '{}'", dealName);
        ExplainableModelResponse<FicheESGModelDTO> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        FicheESGModelDTO result = portfolioService.getPortfolioDealEsg(matched.get(0));
        if (result == null) {
            response.noResults("No ESG data found for: " + dealName, null);
            return response;
        }
        response.success(result, "Found ESG data for: " + matched.get(0));
        return response;
    }

    // ── FOLLOW UPS ───────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<FollowUpSummaryModelDTO>> getDealPortfolioFollowUps(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioFollowUps called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<FollowUpSummaryModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<FollowUpSummaryModelDTO> results = portfolioService.getPortfolioDealFollowUps(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No follow-ups found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " follow-up(s) for: " + matched.get(0));
        return response;
    }

    // ── CHECKLISTS ───────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<?>> getDealPortfolioChecklists(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioChecklists called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<?>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<?> results = portfolioService.getPortfolioDealChecklists(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No checklists found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " checklist(s) for: " + matched.get(0));
        return response;
    }

    // ── FORUM ────────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<?>> getDealPortfolioForum(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioForum called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<?>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<?> results = portfolioService.getPortfolioDealForumPosts(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No forum posts found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " post(s) for: " + matched.get(0));
        return response;
    }

    // ── VALUE CREATION ───────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<?>> getDealPortfolioValueCreationPlan(String dealName, String category) {
        log.info("[MODEL TOOL] getDealPortfolioValueCreationPlan called with dealName: '{}', category: '{}'", dealName, category);
        ExplainableModelResponse<List<?>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<?> results = portfolioService.getPortfolioDealValueCreationPlan(matched.get(0), category);
        if (results.isEmpty()) {
            response.noResults("No value creation plans found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " action plan(s) for: " + matched.get(0));
        return response;
    }

    // ── RECEIVABLES ──────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioReceivableSlimDto>> getDealPortfolioReceivables(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioReceivables called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioReceivableSlimDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<PortfolioReceivableSlimDto> results = portfolioService.getDealPortfolioReceivables(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No receivables found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " receivable(s) for: " + matched.get(0));
        return response;
    }

    // ── REMINDERS ────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioReminderSlimDto>> getDealPortfolioReminders(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioReminders called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioReminderSlimDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<PortfolioReminderSlimDto> results = portfolioService.getDealPortfolioReminders(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No reminders found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " reminder(s) for: " + matched.get(0));
        return response;
    }

    // ── COMPLIANCE ALERTS ────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioComplianceAlertSlimDto>> getDealPortfolioComplianceAlerts(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioComplianceAlerts called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioComplianceAlertSlimDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<PortfolioComplianceAlertSlimDto> results = portfolioService.getDealPortfolioComplianceAlerts(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No compliance alerts found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " compliance alert(s) for: " + matched.get(0));
        return response;
    }

    // ── COMPANY OVERVIEW ─────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<EntityResponseModelDTO<Deal, CompanyOverviewData>> getDealPortfolioCompanyOverview(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioCompanyOverview called with dealName: '{}'", dealName);
        ExplainableModelResponse<EntityResponseModelDTO<Deal, CompanyOverviewData>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        EntityResponseModelDTO<Deal, CompanyOverviewData> result = portfolioService.getPortfolioDealCompanyOverview(matched.get(0));
        if (result == null) {
            response.noResults("No company overview found for: " + dealName, null);
            return response;
        }
        response.success(result, "Found company overview for: " + matched.get(0));
        return response;
    }

    // ── ACTIVITIES ───────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<ActivityDealModelDTO>> getDealPortfolioActivities(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioActivities called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<ActivityDealModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<ActivityDealModelDTO> results = portfolioService.getPortfolioDealActivities(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No activities found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " activit(ies) for: " + matched.get(0));
        return response;
    }

    // ── STAKEHOLDERS ─────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<StakeholdersByRoleModelDTO>> getDealPortfolioStakeholders(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioStakeholders called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<StakeholdersByRoleModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<StakeholdersByRoleModelDTO> results = portfolioService.getPortfolioDealStakeholders(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No stakeholders found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " role(s) for: " + matched.get(0));
        return response;
    }

    // ── RELATED DEALS ────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<DealPortfolioSummaryDto> getDealPortfolioRelatedDeals(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioRelatedDeals called with dealName: '{}'", dealName);
        ExplainableModelResponse<DealPortfolioSummaryDto> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        Deal deal = portfolioService.resolvePortfolioDealByName(matched.get(0));
        if (deal == null) {
            response.noResults("No portfolio deal found for: " + dealName, null);
            return response;
        }

        var relatedDeals = portfolioService.getPortfolioDealRelatedDeals(matched.get(0));
        if (relatedDeals == null) {
            response.noResults("No related deals found for: " + dealName, null);
            return response;
        }

        DealPortfolioSummaryDto summary = portfolioMapper.relatedDealsDtoToDealPortfolioSummaryDto(relatedDeals);
        portfolioService.populateDealPortfolioSummaryFromRelatedDeals(relatedDeals, summary);
        response.success(summary, "Found related deals for: " + matched.get(0));
        return response;
    }

    // ── GOVERNANCE ───────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<GovernanceViewModelDTO> getDealPortfolioGovernance(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioGovernance called with dealName: '{}'", dealName);
        ExplainableModelResponse<GovernanceViewModelDTO> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        GovernanceViewModelDTO result = portfolioService.getPortfolioDealGovernance(matched.get(0));
        if (result == null) {
            response.noResults("No governance data found for: " + dealName, null);
            return response;
        }
        response.success(result, "Found governance data for: " + matched.get(0));
        return response;
    }

    // ── SHAREHOLDING ─────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<EntityResponseModelDTO<Deal, ShareholdingModelDTO>> getDealPortfolioShareholding(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioShareholding called with dealName: '{}'", dealName);
        ExplainableModelResponse<EntityResponseModelDTO<Deal, ShareholdingModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        EntityResponseModelDTO<Deal, ShareholdingModelDTO> result = portfolioService.getPortfolioDealShareholding(matched.get(0));
        if (result == null) {
            response.noResults("No shareholding data found for: " + dealName, null);
            return response;
        }
        response.success(result, "Found shareholding data for: " + matched.get(0));
        return response;
    }

    // ── CO-INVESTORS ─────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<Set<CoInvestorModelDTO>> getDealPortfolioCoInvestors(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioCoInvestors called with dealName: '{}'", dealName);
        ExplainableModelResponse<Set<CoInvestorModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        Set<CoInvestorModelDTO> result = portfolioService.getPortfolioDealCoInvestors(matched.get(0));
        if (result == null) {
            response.noResults("No co-investors found for: " + dealName, null);
            return response;
        }
        response.success(result, "Found co-investors for: " + matched.get(0));
        return response;
    }

    // ── HISTORY ──────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<EntityResponseModelDTO<Deal, PortfolioDealHistory>> getDealPortfolioHistory(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioHistory called with dealName: '{}'", dealName);
        ExplainableModelResponse<EntityResponseModelDTO<Deal, PortfolioDealHistory>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        EntityResponseModelDTO<Deal, PortfolioDealHistory> result = portfolioService.getPortfolioDealHistory(matched.get(0));
        if (result == null) {
            response.noResults("No history found for: " + dealName, null);
            return response;
        }
        response.success(result, "Found history for: " + matched.get(0));
        return response;
    }

    // ── DOCUMENTS ────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<DocumentModelDTO>> getDealPortfolioDocuments(String dealName, String documentType) {
        log.info("[MODEL TOOL] getDealPortfolioDocuments called with dealName: '{}', documentType: '{}'", dealName, documentType);
        ExplainableModelResponse<List<DocumentModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<DocumentModelDTO> results = portfolioService.getPortfolioDealDocuments(matched.get(0), documentType);
        if (results.isEmpty()) {
            response.noResults("No documents found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " document(s) for: " + matched.get(0));
        return response;
    }

    // ── AFFILIATES ───────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<PortfolioDealAffiliateSimpleDto>> getDealPortfolioAffiliates(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioAffiliates called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<PortfolioDealAffiliateSimpleDto>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<PortfolioDealAffiliateSimpleDto> results = portfolioService.getPortfolioDealAffiliates(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No affiliates found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " affiliate(s) for: " + matched.get(0));
        return response;
    }

    // ── ACTIONS ──────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<ActionModelDTO>> getDealPortfolioActions(String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioActions called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<ActionModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        List<ActionModelDTO> results = portfolioService.getPortfolioDealActions(matched.get(0));
        if (results.isEmpty()) {
            response.noResults("No actions found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found: " + results.size() + " action(s) for: " + matched.get(0));
        return response;
    }

    // ── METRICS ──────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealDetailsModelDTO, String>>> getPortfolioDealMetrics(
            String dealName, String category) {
        log.info("[MODEL TOOL] getPortfolioDealMetrics called with dealName: '{}', category: '{}'", dealName, category);
        ExplainableModelResponse<List<EntityResponseModelDTO<DealDetailsModelDTO, String>>> response = new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        Object result = dealTool.getDealMetricsByName(matched.get(0), category);
        List<EntityResponseModelDTO<DealDetailsModelDTO, String>> results =
                result instanceof List ? (List<EntityResponseModelDTO<DealDetailsModelDTO, String>>) result : List.of();

        if (results.isEmpty()) {
            response.noResults("No metrics found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found metrics for: " + matched.get(0));
        return response;
    }

    // ── IMPACT DATA ──────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<DealDetailsModelDTO, List<ImpactDataModelDTO>>>> getDealPortfolioImpactData(
            String dealName) {
        log.info("[MODEL TOOL] getDealPortfolioImpactData called with dealName: '{}'", dealName);
        ExplainableModelResponse<List<EntityResponseModelDTO<DealDetailsModelDTO, List<ImpactDataModelDTO>>>> response =
                new ExplainableModelResponse<>();

        List<String> matched = portfolioSearchTool.resolveDealNames(response, List.of(dealName));
        if (matched == null) return response;

        Deal deal = portfolioService.resolvePortfolioDealByName(matched.get(0));
        if (deal == null || !portfolioService.isActivePortfolioDeal(deal)) {
            response.noResults("Deal not in active portfolio: " + dealName, null);
            return response;
        }

        DealDetailsModelDTO details = dealMapper.dealToDealDetailsModelDTO(deal);
        List<ImpactDataModelDTO> impacts = deal.getCompany().getImpacts().stream()
                .map(impactDataMapper::toImpactDataModelDto)
                .collect(Collectors.toList());

        List<EntityResponseModelDTO<DealDetailsModelDTO, List<ImpactDataModelDTO>>> results =
                List.of(new EntityResponseModelDTO<>(details, impacts));

        if (impacts.isEmpty()) {
            response.noResults("No impact data found for: " + dealName, null);
            return response;
        }
        response.success(results, "Found impact data for: " + matched.get(0));
        return response;
    }
}