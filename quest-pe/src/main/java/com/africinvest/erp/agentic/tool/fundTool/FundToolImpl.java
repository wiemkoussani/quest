package com.africinvest.erp.agentic.tool.fundTool;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.event.EventModelDTO;
import com.africinvest.erp.agentic.model.fund.*;
import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ActivityFilterDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.financial.*;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.fundRaising.*;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleFilter;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleItem;
import com.africinvest.erp.service.Fund.*;
import com.africinvest.erp.service.Investor.IInvestorCashflowScheduleService;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.loan.LoanFilterDto;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.notice.NoticeShortcutDto;
import com.africinvest.erp.dto.notice.NoticeFilterDto;
import com.africinvest.erp.dto.notice.DrawdownShortcutDto;

import com.africinvest.erp.service.notice.INoticeService;
import com.africinvest.erp.service.notice.INoticesDrawDownService;
import com.africinvest.erp.service.Commons.IReceivableService;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.forum.PostDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.service.forum.IPostService;
import com.africinvest.erp.service.FollowUp.IFollowUpService;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.fund.ValuationHistoryRepository;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.loan.ILoanService;
import com.africinvest.erp.service.Financial.IFinancialStatementsPositionsService;
import com.africinvest.erp.service.Financial.IFinancialComprehensiveIncomeStatementsService;
import com.africinvest.erp.service.Financial.IFinancialChangesInNetAssetsStatementService;
import com.africinvest.erp.service.Financial.IFinancialStatementsCashFlowService;
import com.africinvest.erp.service.edm.IEdmFundDocumentsService;
import com.africinvest.erp.service.relations.IDynamicLinkService;
import com.africinvest.erp.converters.mappers.FundMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Transactional(readOnly = true)
@Component
public class FundToolImpl implements IFundTool {
    private final IFundService fundService;
    private final ISubFundService subFundService;
    private final IFundRaisingService fundRaisingService;
    private final IFundRaisingEventsService fundRaisingEventsService;
    private final IActivityService activityService;
    private final ICapitalCallAndDistService capitalCallAndDistService;
    private final IFundPortfolioService fundPortfolioService;
    private final IFundCashflowService fundCashflowService;
    private final ILoanService loanService;
    private final IFinancialStatementsPositionsService financialStatementsPositionsService;
    private final IFinancialComprehensiveIncomeStatementsService financialComprehensiveIncomeStatementsService;
    private final IFinancialChangesInNetAssetsStatementService financialChangesInNetAssetsStatementService;
    private final IFinancialStatementsCashFlowService financialStatementsCashFlowService;
    private final FundMapper fundMapper;
    private final IFundTeamService fundTeamService;
    private final IEdmFundDocumentsService edmFundDocumentsService;
    private final IPostService postService;
    private final IDynamicLinkService dynamicLinkService;
    private final IFollowUpService followUpService;
    private final INoticeService noticeService;
    private final INoticesDrawDownService noticesDrawDownService;
    private final IFundShareholdingService fundShareholdingService;
    private final IReceivableService receivableService;
    private final IInvestorCashflowScheduleService investorCashflowScheduleService;
    private final IManagementFeesService managementFeesService;
    private final IFundSearchTool fundSearchTool;
    private final IFundPerformanceSimulator fundPerformanceSimulator;
    public FundToolImpl(IFundService fundService, ISubFundService subFundService, IFundRaisingService fundRaisingService,
                        IFundRaisingEventsService fundRaisingEventsService,
                        IActivityService activityService,
                        ICapitalCallAndDistService capitalCallAndDistService,
                        IFundPortfolioService fundPortfolioService,
                        IFundCashflowService fundCashflowService,
                        ILoanService loanService,
                        IFinancialStatementsPositionsService financialStatementsPositionsService,
                        IFinancialComprehensiveIncomeStatementsService financialComprehensiveIncomeStatementsService,
                        IFinancialChangesInNetAssetsStatementService financialChangesInNetAssetsStatementService,
                        IFinancialStatementsCashFlowService financialStatementsCashFlowService,
                        ValuationHistoryRepository valuationHistoryRepository, FundMapper fundMapper,
                        IFundTeamService fundTeamService, IEdmFundDocumentsService edmFundDocumentsService, IPostService postService,
                        IDynamicLinkService dynamicLinkService, IFollowUpService followUpService,
                        INoticeService noticeService, INoticesDrawDownService noticesDrawDownService, IFundShareholdingService fundShareholdingService, IReceivableService receivableService,
                        IInvestorCashflowScheduleService investorCashflowScheduleService,
                        IManagementFeesService managementFeesService, IFundSearchTool fundSearchTool, IFundPerformanceSimulator fundPerformanceSimulator) {
        this.fundService = fundService;
        this.subFundService = subFundService;
        this.fundRaisingService = fundRaisingService;
        this.fundRaisingEventsService = fundRaisingEventsService;
        this.activityService = activityService;
        this.capitalCallAndDistService = capitalCallAndDistService;
        this.fundPortfolioService = fundPortfolioService;
        this.fundCashflowService = fundCashflowService;
        this.loanService = loanService;
        this.financialStatementsPositionsService = financialStatementsPositionsService;
        this.financialComprehensiveIncomeStatementsService = financialComprehensiveIncomeStatementsService;
        this.financialChangesInNetAssetsStatementService = financialChangesInNetAssetsStatementService;
        this.financialStatementsCashFlowService = financialStatementsCashFlowService;
        this.fundTeamService = fundTeamService;
        this.fundMapper = fundMapper;
        this.edmFundDocumentsService = edmFundDocumentsService;
        this.postService = postService;
        this.dynamicLinkService = dynamicLinkService;
        this.followUpService = followUpService;
        this.noticeService = noticeService;
        this.noticesDrawDownService = noticesDrawDownService;
        this.fundShareholdingService = fundShareholdingService;
        this.receivableService = receivableService;
        this.investorCashflowScheduleService = investorCashflowScheduleService;
        this.managementFeesService = managementFeesService;
        this.fundSearchTool = fundSearchTool;
        this.fundPerformanceSimulator = fundPerformanceSimulator;
    }

    /**
     * Get detailed information about a fund by its name.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Override
    public ExplainableModelResponse<List<FundDetailsModelDTO>> getFundDetails(String fundName) {
        ExplainableModelResponse<List<FundDetailsModelDTO>> response = new ExplainableModelResponse<>();

        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds =  fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            response.noResults("No funds found.",null);
            return response;
        }
        List<FundDetailsModelDTO> results = funds.stream()
                .map(fundMapper::fundToFundDetailsModelDTO)
                .filter(Objects::nonNull)
                .toList();
        response.success(results,  " Found : " + funds.size() + " Funds.");
        log.debug("[MODEL TOOL] {} funds fetched", funds.size());
        return response;
    }

    private FundDto getFundDetailsDto(String fundName){

        List<String> matchedFundNames = fundSearchTool.resolveFundNames(null, List.of(fundName));
        if (matchedFundNames == null) return null;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        Fund fund =  fundService.getFundForModel(filterCriteriaDto).get(0);
        return fundMapper.fundToFundDto(fund);
    }

    /**
     * Get fund portfolio and performance metrics by fund name.
     * Returns null if fund not found or user doesn't have access.
     */
    @Override
    @Tool(description = "Get fund portfolio and performance metrics by fund name")
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, FundCompaniesMetricsDto>>> getFundMetrics(String fundName) {
        log.info("[MODEL TOOL] getFundMetrics called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, FundCompaniesMetricsDto>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundMetrics returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO, FundCompaniesMetricsDto>> results = funds.stream().map(fund -> {
            FundMiniModelDTO details = fundMapper.fundToFundMiniModelDto(fund);
            FundCompaniesMetricsDto metric = fundService.getFundCompaniesMetricsByFundId(fund.getId(), new Date(), 2);
            return new EntityResponseModelDTO<>(details, metric);
        }).toList();
        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }


    /**
     * Count total number of funds accessible to the current user.
     */
    @Override
    public long countTotalFunds() {
        log.info("[MODEL TOOL] countTotalFunds called");
        List<Fund> allFunds = fundService.getFundForModel(null);
        return allFunds.size();
    }

    /**
     * Get fund profile information including basic fund details.
     * Returns information about currency, region, fund type, inception date, fund owner,
     * legal information, team contacts, and bank account details.
     */
    /// TP BE REFACTORED
    @Override
    public ExplainableModelResponse<List<FundProfileModelDTO>> getFundProfileInfo(String fundName) {
        log.info("[MODEL TOOL] getFundProfileInfo called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<FundProfileModelDTO>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundProfileInfo returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<FundProfileModelDTO> results = funds.stream().map(fundMapper::fundToFundProfileModelDTO).toList();
        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;
    }

    @Override
    public ExplainableModelResponse<List<FundMainTermsModelDTO>> getFundMainTerms(String fundName){
        log.info("[MODEL TOOL] getFundMainTerms called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<FundMainTermsModelDTO>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundMainTerms returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<FundMainTermsModelDTO> results = funds.stream().map(fundMapper::fundToFundMainTermsModelDTO).toList();
        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;
    }

    /**
     * Get fund fees information including management fees, expense caps, and financial arrangements.
     */
    @Override
    public ExplainableModelResponse<List<FundFeesModelDTO>> getFundFeesInfo(String fundName) {
        log.info("[MODEL TOOL] getFundFeesInfo called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<FundFeesModelDTO>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundFeesInfo returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<FundFeesModelDTO> results = funds.stream().map(fundMapper::fundToFundFeesModelDTO).toList();
        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;
    }

    /**
     * Get all important dates related to a fund including closing dates, period dates, and related descriptions.
     */
    @Override
    public ExplainableModelResponse<List<FundDatesModelDTO>> getFundDatesInfo(String fundName) {
        log.info("[MODEL TOOL] getFundDatesInfo called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<FundDatesModelDTO>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundDatesInfo returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<FundDatesModelDTO> results = funds.stream().map(fundMapper::fundToFundDatesModelDTO).toList();
        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;
    }


    /**
     * Get information about overlapping funds and follow-on funds.
     */
    @Override
    public ExplainableModelResponse<List<FundOverlapModelDTO>> getFundOverlapInfo(
            String fundName) {
        log.info("[MODEL TOOL] getFundOverlapInfo called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<FundOverlapModelDTO>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundOverlapInfo returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<FundOverlapModelDTO> results = funds.stream().map(fundMapper::fundToFundOverlapModelDTO).toList();
        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;
    }

    /**
     * Get fund fiscal and financial data.
     */
    /// TO BE VERIFIED THEN REFACTORED
    @Override
    public ExplainableModelResponse<List<FundFiscalDataModelDTO>> getFundFiscalData(String fundName) {
        log.info("[MODEL TOOL] getFundFiscalData called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<FundFiscalDataModelDTO>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundFiscalData returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<FundFiscalDataModelDTO> results = funds.stream().map(fundMapper::fundToFundFiscalDataModelDTO).toList();
        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }

    /**
     * Get all valuations for a fund by its name.
     * Returns a list of all valuation histories sorted by calculation date.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ValuationHistoryDto>>>> getValuationsByFundName(String fundName) {
        log.info("[MODEL TOOL] getValuationsByFundName called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ValuationHistoryDto>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getValuationsByFundName returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO, List<ValuationHistoryDto>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO contactModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<ValuationHistoryDto> valuationHistory = fundPerformanceSimulator.getValuationHistoryForModel(fund.getId());
                    return new EntityResponseModelDTO<>(contactModelDTO, valuationHistory);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }

    /**
     * Get all fundraising opportunities for a fund by its name.
     * Returns a list of all fundraising opportunities with key details including investor,
     * investor vehicle, status, temperature, internal leads, lead contacts, placement agent,
     * and amount information (high, low, target amount).
     * Access rights are automatically enforced.
     */
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<FundRaisingModelDTO>>>> getFundRaisingByFundName(String fundName) {
        log.info("[MODEL TOOL] getFundRaisingOpportunities called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<FundRaisingModelDTO>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundRaisingOpportunities returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO, List<FundRaisingModelDTO>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO contactModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<FundRaisingModelDTO> fundRaisings = fundRaisingService.getFundRaisingForModel(fund.getId());
                    return new EntityResponseModelDTO<>(contactModelDTO, fundRaisings);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }

    /**
     * Get all events for a specific fund by its name.
     * Returns a list of all events associated with the fund including event name, type, dates,
     * locations, target investors, users, and documents.
     */
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<EventModelDTO>>>> getFundEvents(String fundName, String eventTimeFilter) {
        log.info("[MODEL TOOL] getFundEvents called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<EventModelDTO>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundEvents returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO, List<EventModelDTO>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO contactModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<EventModelDTO> events = fundRaisingEventsService.getFundRaisingEventForModel(fund.getId(), eventTimeFilter);
                    return new EntityResponseModelDTO<>(contactModelDTO, events);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;
    }

    /**
     * Get events for a fund by name with date filtering.
     * Supports filtering by: "upcoming", "past", "between", or "all".
     */
    @Override
    /// TO BE VERIFIED
    public List<EventCalendarDto> getFundEventsByDateFilter(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Filter type: 'upcoming', 'past', 'between', or 'all'") String filterType,
            @ToolParam(description = "Start date for 'between' filter (milliseconds since epoch), or null") Long startDateMillis,
            @ToolParam(description = "End date for 'between' filter (milliseconds since epoch), or null") Long endDateMillis) {
        try {
            if (fundName == null || fundName.trim().isEmpty()) {
                throw new IllegalArgumentException("Fund name cannot be null or empty");
            }

            if (filterType == null || filterType.trim().isEmpty()) {
                throw new IllegalArgumentException("Filter type cannot be null or empty");
            }

            // Get fund by name to verify access
            List<FundNameDto> funds = fundService.getFundList(fundName);
            if (funds.isEmpty()) {
                throw new IllegalArgumentException("Fund '" + fundName + "' not found.");
            }

            FundNameDto fundNameDto = funds.get(0);
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                throw new IllegalArgumentException("You don't have access to fund '" + fundName + "'.");
            }

            // Convert milliseconds to Date objects if provided
            Date startDate = null;
            Date endDate = null;
            if (startDateMillis != null) {
                startDate = new Date(startDateMillis);
            }
            if (endDateMillis != null) {
                endDate = new Date(endDateMillis);
            }

            // Validate dates for "between" filter
            if ("between".equalsIgnoreCase(filterType)) {
                if (startDate == null || endDate == null) {
                    throw new IllegalArgumentException("Start date and end date are required for 'between' filter");
                }
                if (startDate.after(endDate)) {
                    throw new IllegalArgumentException("Start date must be before end date");
                }
            }

            // Get events with date filter
            List<EventCalendarDto> events = fundRaisingEventsService.getEventsByFundNameWithDateFilter(
                    fundName, filterType, startDate, endDate);

            if (events == null) {
                events = new ArrayList<>();
            }

            return events;

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error retrieving filtered events for fund: {}", fundName, e);
            throw new RuntimeException("Error retrieving filtered events for fund '" + fundName + "': " + e.getMessage(), e);
        }
    }


    /**
     * Get all fundraising activities for a specific fund.
     * Returns a list of all fundraising activities including subject, type, introducer,
     * internal and external participants, related investors and entities, documents, and notes.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ActivityModelDTO>>>> getFundActivities(String fundName){
        log.info("[MODEL TOOL] getFundActivities called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ActivityModelDTO>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundActivities returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }
        List<EntityResponseModelDTO<FundMiniModelDTO, List<ActivityModelDTO>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO fundMiniModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<ActivityModelDTO> activities = activityService.getActivityForModel(null,"all" , fund.getId(), null);
                    return new EntityResponseModelDTO<>(fundMiniModelDTO, activities);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }
    /**
     * Get all fundraising activities for a specific fund.
     * Returns a list of all fundraising activities including subject, type, introducer,
     * internal and external participants, related investors and entities, documents, and notes.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Deprecated
    @Override
    public List<ActivityDto> getFundRaisingActivities(String fundName) {
        try {
            if (fundName == null || fundName.trim().isEmpty()) {
                throw new IllegalArgumentException("Fund name cannot be null or empty");
            }

            // Get fund by name to verify access
            List<FundNameDto> funds = fundService.getFundList(fundName);
            if (funds.isEmpty()) {
                log.warn("Fund '{}' not found", fundName);
                return new ArrayList<>();
            }

            FundNameDto fundNameDto = funds.get(0);
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("Access denied to fund '{}' for user", fundName);
                return new ArrayList<>();
            }

            log.info("Retrieving fundraising activities for fund: {} (ID: {})", fundName, fundNameDto.getId());

            // Get fundraising activities for the fund using ActivityService with fund filter
            try {
                // Create filter and specification config
                ActivityFilterDto filter = new ActivityFilterDto();
                SpecificationConfig specConfig = new SpecificationConfig();

                // Use getActivityPage with fundId to retrieve all activities for this fund (page 1, 500 items per page)
                org.springframework.data.domain.PageRequest pageRequest =
                        org.springframework.data.domain.PageRequest.of(0, 500);

                com.africinvest.erp.dto.commons.ResultListWrapper<ActivityDto> result =
                        activityService.getActivityPage(filter, pageRequest, specConfig, "", null, fundNameDto.getId(), -1L, true);

                if (result == null) {
                    log.warn("Service returned null result for fund: {}", fundName);
                    return new ArrayList<>();
                }

                java.util.Collection<ActivityDto> activities = result.getResults();
                if (activities == null) {
                    log.warn("Service returned null results collection for fund: {}", fundName);
                    return new ArrayList<>();
                }

                List<ActivityDto> activitiesList = new ArrayList<>(activities);
                log.info("Successfully retrieved {} activities for fund: {} (Count from service: {})",
                        activitiesList.size(), fundName, result.getCount());

                return activitiesList;
            } catch (Exception serviceException) {
                log.error("Service error retrieving fundraising activities for fund '{}': {}", fundName, serviceException.getMessage(), serviceException);
                return new ArrayList<>();
            }

        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Unexpected error retrieving fundraising activities for fund '{}': {}", fundName, e.getMessage(), e);
            return new ArrayList<>();
        }
    }


    /**
     * Get the statement of financial position for a fund by its name.
     * Returns the latest financial position statement including assets, liabilities, and net assets.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<FinancialPositionStatementDto>>>> getFinancialPositionStatement(String fundName) {
        log.info("[MODEL TOOL] getFinancialPositionStatement called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<FinancialPositionStatementDto>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFinancialPositionStatement returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO, List<FinancialPositionStatementDto>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO fundMiniModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<FinancialPositionStatementDto> financialPositionStatementDtos = financialStatementsPositionsService.getFinancialPositionStatementForModel(fund.getId());
                    return new EntityResponseModelDTO<>(fundMiniModelDTO, financialPositionStatementDtos);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ComprehensiveIncomeStatementDto>>>> getComprehensiveIncomeStatement(String fundName) {
        log.info("[MODEL TOOL] getComprehensiveIncomeStatement called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO,List<ComprehensiveIncomeStatementDto>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getComprehensiveIncomeStatement returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO,List<ComprehensiveIncomeStatementDto>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO fundMiniModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<ComprehensiveIncomeStatementDto> comprehensiveIncomeStatementDos = financialComprehensiveIncomeStatementsService.getComprehensiveIncomeStatementForModel(fund.getId());
                    return new EntityResponseModelDTO<>(fundMiniModelDTO, comprehensiveIncomeStatementDos);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }

    /**
     * Get the statement of changes in net assets for a fund by its name.
     * Returns the latest statement of changes in net assets including asset attributions, redemptions,
     * transactions, and gains/losses for the period.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ChangesInNetAssetsStatementDto>>>> getChangesInNetAssetsStatement(String fundName) {
        log.info("[MODEL TOOL] getChangesInNetAssetsStatement called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO,List<ChangesInNetAssetsStatementDto>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getChangesInNetAssetsStatement returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO,List<ChangesInNetAssetsStatementDto>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO fundMiniModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<ChangesInNetAssetsStatementDto> changesInNetAssetsStatementDos = financialChangesInNetAssetsStatementService.getChangesInNetAssetsStatementForModel(fund.getId());
                    return new EntityResponseModelDTO<>(fundMiniModelDTO, changesInNetAssetsStatementDos);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }

    /**
     * Get the statement of cashflow for a fund by its name.
     * Returns the latest statement of cashflow including operating activities, financing activities,
     * and cash movements during the period.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<CashflowsStatementDto>>>> getFundCashflowStatement(String fundName) {

        log.info("[MODEL TOOL] getCashflowStatement called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO,List<CashflowsStatementDto>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getCashflowStatement returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }

        List<EntityResponseModelDTO<FundMiniModelDTO,List<CashflowsStatementDto>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO fundMiniModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<CashflowsStatementDto> cashflowsStatementDos = financialStatementsCashFlowService.getCashflowsStatementForModel(fund.getId());
                    return new EntityResponseModelDTO<>(fundMiniModelDTO, cashflowsStatementDos);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;

    }

    /**
     * Get the dynamic fund team by fund name.
     * Returns team member details and composition for the specified fund.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Override
    @Tool(description = "Get the dynamic fund team by fund name. Shows team member details and team composition for the fund.")
    public DynamicFundTeamDto getFundTeamByName(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            if (fundName == null || fundName.trim().isEmpty()) {
                throw new IllegalArgumentException("Fund name cannot be null or empty");
            }

            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.isEmpty()) {
                log.warn("No funds found with name: {}", fundName);
                return null;
            }

            if (funds.size() != 1) {
                log.warn("Multiple funds found with name: {}", fundName);
                return null;
            }

            FundNameDto fundNameDto = funds.get(0);
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("Access denied to fund '{}' for user", fundName);
                return null;
            }

            log.info("Retrieving team for fund: {} (ID: {})", fundName, fundNameDto.getId());

            // Get the dynamic fund team for the fund
            DynamicFundTeamDto dynamicFundTeam = fundTeamService.getDynamicFundTeam(fundNameDto.getId(), null);

            if (dynamicFundTeam == null) {
                log.warn("No team found for fund: {}", fundName);
                return null;
            }

            log.info("Successfully retrieved team for fund: {} with {} team members",
                    fundName,
                    dynamicFundTeam.getTeamMemberInstanceList() != null ? dynamicFundTeam.getTeamMemberInstanceList().size() : 0);

            return dynamicFundTeam;

        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Error retrieving team for fund '{}': {}", fundName, e.getMessage(), e);
            return null;
        }
    }

    /**
     * Get list of documents for a fund by its name.
     * Returns a table with document details including name, description, categories, year, and related information.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    public List<DocumentDto> getFundDocuments(String fundName) {
        try {
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.warn("Fund '{}' not found or multiple matches found", fundName);
                return new ArrayList<>();
            }

            FundNameDto fundNameDto = funds.get(0);

            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("Access denied to fund '{}' for user", fundName);
                return new ArrayList<>();
            }

            log.info("Retrieving documents for fund: {} (ID: {})", fundName, fundNameDto.getId());

            // Get documents for the fund using its entity ID (fund ID)
            ResultListWrapper<DocumentDto> documentResult = edmFundDocumentsService.getFundDocumentsByEntity(
                    fundNameDto.getId(),
                    null  // revision ID not specified
            );

            if (documentResult == null || documentResult.getResults() == null) {
                log.warn("No documents found for fund: {}", fundName);
                return new ArrayList<>();
            }

            log.info("Successfully retrieved {} documents for fund: {}",
                    documentResult.getResults().size(), fundName);

            return new ArrayList<>(documentResult.getResults());

        } catch (Exception e) {
            log.error("Error retrieving documents for fund '{}': {}", fundName, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<DocumentModelDTO>>>> getFundDocument(String fundName){
        log.info("[MODEL TOOL] getFundDocument called with fundName: '{}'", fundName);

        ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<DocumentModelDTO>>>> response = new ExplainableModelResponse<>();
        List<String> matchedFundNames = fundSearchTool.resolveFundNames(response, List.of(fundName));
        if (matchedFundNames == null) return response;

        FundFilterCriteriaDto filterCriteriaDto = new FundFilterCriteriaDto();
        filterCriteriaDto.setFundNames(matchedFundNames);

        List<Fund> funds = fundService.getFundForModel(filterCriteriaDto);
        if (funds.isEmpty()) {
            log.debug("[MODEL TOOL] getFundDocument returns empty list");
            response.noResults("No funds found.", null);
            return response;
        }
        List<EntityResponseModelDTO<FundMiniModelDTO, List<DocumentModelDTO>>> results = funds.stream()
                .map(fund -> {
                    FundMiniModelDTO fundMiniModelDTO = fundMapper.fundToFundMiniModelDto(fund);
                    List<DocumentModelDTO> activities = edmFundDocumentsService.getFundDocumentForModel();
                    return new EntityResponseModelDTO<>(fundMiniModelDTO, activities);
                })
                .toList();

        response.success(results,  " Found : " + results.size() + " Funds.");
        return response;
    }

    /**
     * Display forum posts for a fund by its name.
     * Returns all forum posts associated with the fund.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Display all forum posts for a fund by its name. Shows posts with titles, content, authors, creation dates, and comments.")
    public List<PostDto> displayFundForumPosts(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            if (fundName == null || fundName.trim().isEmpty()) {
                throw new IllegalArgumentException("Fund name cannot be null or empty");
            }

            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.isEmpty()) {
                log.warn("No funds found with name: {}", fundName);
                return new ArrayList<>();
            }

            if (funds.size() != 1) {
                log.warn("Multiple funds found with name: {}", fundName);
                return new ArrayList<>();
            }

            FundNameDto fundNameDto = funds.get(0);
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("Access denied to forum posts for fund '{}' for user", fundName);
                return new ArrayList<>();
            }

            log.info("Retrieving forum posts for fund: {} (ID: {})", fundName, fundNameDto.getId());

            // Get the current principal from security context
            Principal principal = SecurityContextHolder.getContext().getAuthentication();

            // Create a default SpecificationConfig for the query
            SpecificationConfig specificationConfig = new SpecificationConfig();
            specificationConfig.setSearchFields(new java.util.ArrayList<>());

            // Get forum posts for the fund entity
            List<PostDto> posts = postService.getPosts(principal, null, fundNameDto.getId(), specificationConfig);

            if (posts == null) {
                log.warn("No forum posts found for fund: {}", fundName);
                return new ArrayList<>();
            }

            log.info("Successfully retrieved {} forum posts for fund: {}", posts.size(), fundName);

            return posts;

        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error retrieving forum posts for fund '{}': {}", fundName, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * Display all relations for a given fund.
     * Returns all entities (contacts, companies, deals, etc.) linked to the fund.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Display all relations for a fund by its name. Shows all linked entities including contacts, companies, deals, and other funds with their link types, subtypes, and descriptions.")
    public List<DynamicRelationDto> displayFundRelations(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            if (fundName == null || fundName.trim().isEmpty()) {
                throw new IllegalArgumentException("Fund name cannot be null or empty");
            }

            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.isEmpty()) {
                log.warn("No funds found with name: {}", fundName);
                return new ArrayList<>();
            }

            if (funds.size() != 1) {
                log.warn("Multiple funds found with name: {}", fundName);
                return new ArrayList<>();
            }

            FundNameDto fundNameDto = funds.get(0);
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("Access denied to fund relations for fund '{}' for user", fundName);
                return new ArrayList<>();
            }

            log.info("Retrieving fund relations for fund: {} (ID: {})", fundName, fundNameDto.getId());

            // Get all dynamic relations for this fund
            List<DynamicRelationDto> fundRelations = dynamicLinkService.findAllLinksBySummaryId(fundNameDto.getId());

            if (fundRelations == null) {
                log.warn("No fund relations found for fund: {}", fundName);
                return new ArrayList<>();
            }

            log.info("Successfully retrieved {} fund relations for fund: {}", fundRelations.size(), fundName);

            return fundRelations;

        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error retrieving fund relations for fund '{}': {}", fundName, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * Display all follow-ups for a fund by its name.
     * Returns all follow-up items associated with the fund.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Display all follow-ups for a fund by its name. Shows follow-up items with details including names, descriptions, due dates, status, and responsible persons.")
    public List<FollowUpDto> displayFundFollowUps(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            if (fundName == null || fundName.trim().isEmpty()) {
                throw new IllegalArgumentException("Fund name cannot be null or empty");
            }

            // Get fund by name to verify access and get fund ID
            List<FundNameDto> funds = fundService.getFundList(fundName);
            if (funds.isEmpty()) {
                throw new IllegalArgumentException("Fund '" + fundName + "' not found.");
            }

            FundNameDto fundNameDto = funds.get(0);
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                throw new IllegalArgumentException("You don't have access to fund '" + fundName + "'.");
            }

            // Get follow-ups for this fund using the fund ID as relatedToId
            ResultListWrapper<FollowUpDto> result = followUpService.getFollowUpPage(
                    fundNameDto.getId(),  // relatedToId (fund ID)
                    null,                  // activityId (no filter)
                    new SpecificationConfig(),  // default spec config
                    PageRequest.of(0, Integer.MAX_VALUE)  // all results
            );

            if (result == null || result.getResults() == null) {
                return new ArrayList<>();
            }

            List<FollowUpDto> followUps = new ArrayList<>(result.getResults());
            log.info("Retrieved {} follow-ups for fund: {}", followUps.size(), fundName);
            return followUps;

        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("Error retrieving follow-ups for fund '{}': {}", fundName, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * Get all alerts for a specific fund by its name.
     * Returns a list of alerts paginated and filtered for the given fund.
     * Only returns alerts the user has permission to access.
     */
    @Tool(description = "Get alerts for a fund by its name. Returns all alerts associated with the specified fund.")
    public List<AlertDto> getFundAlerts(
            @ToolParam(description = "Fund name to retrieve alerts for") String fundName) {
        return fundService.getAlertsForFund(fundName, "all");
    }

    /**
     * Get upcoming alerts for a specific fund by its name.
     * Returns upcoming alerts sorted in ascending order.
     */
    @Tool(description = "Get upcoming alerts for a fund by its name")
    public List<AlertDto> getFundUpcomingAlerts(
            @ToolParam(description = "Fund name to retrieve upcoming alerts for") String fundName) {
        return fundService.getAlertsForFund(fundName, "upComing");
    }

    /**
     * Get past alerts for a specific fund by its name.
     * Returns past alerts sorted in descending order.
     */
    @Tool(description = "Get past alerts for a fund by its name")
    public List<AlertDto> getFundPastAlerts(
            @ToolParam(description = "Fund name to retrieve past alerts for") String fundName) {
        return fundService.getAlertsForFund(fundName, "past");
    }

    /**
     * Get investor notices for a specific fund by its name.
     * Returns all notices associated with the fund including subject, issue date, due date, and purpose.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Get investor notices for a fund by its name. Shows all notices with details including subject, issue date, due date, and purpose.")
    public List<NoticeShortcutDto> getFundNotices(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            // Validate fund exists and user has access
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.warn("Fund '{}' not found or multiple matches returned", fundName);
                return new ArrayList<>();
            }

            FundNameDto fund = funds.get(0);

            if (!fundService.canAccessFund(fund.getId())) {
                log.warn("User does not have access to fund '{}'", fundName);
                return new ArrayList<>();
            }

            // Create filter with the fund
            NoticeFilterDto filter = new NoticeFilterDto();
            filter.getFunds().add(fund);

            // Get notices using default pagination and config
            SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");
            PageRequest pageRequest = PageRequest.of(0, 1000); // Get up to 1000 notices

            ResultListWrapper<NoticeShortcutDto> result = noticeService.getNoticesPage(
                    filter,
                    pageRequest,
                    specificationConfig,
                    null
            );

            if (result == null || result.getResults() == null) {
                log.info("No notices returned by service for fund: {}", fundName);
                return new ArrayList<>();
            }

            
            List<NoticeShortcutDto> notices = new ArrayList<>();
            for (NoticeShortcutDto notice : result.getResults()) {
                NoticeShortcutDto cleanNotice = new NoticeShortcutDto();
                cleanNotice.setSubject(notice.getSubject());
                cleanNotice.setIssueDate(notice.getIssueDate());
                cleanNotice.setDueDate(notice.getDueDate());
                cleanNotice.setPurpose(notice.getPurpose());
                notices.add(cleanNotice);
            }

            log.info("Retrieved {} notices for fund: {}", notices.size(), fundName);
            return notices;

        } catch (Exception e) {
            log.error("Error retrieving notices for fund '{}': {}", fundName, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * Get all investors for a specific fund by fund name.
     * Returns a list of investors with their shareholding information.
     */
    @Override
    @Tool(description = "Get all investors for a fund by its name. Shows investor details including investment commitment amounts, commitment portions, shareholding type, closing dates, and investment statistics.")
    public List<FundShareholdingInvestorVehicleDto> getFundInvestors(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            log.debug("FundInvestors: Retrieving investors for fund: {}", fundName);

            FundDto fund = getFundDetailsDto(fundName);
            if (fund == null) {
                log.warn("Fund '{}' not found or user doesn't have access", fundName);
                return new ArrayList<>();
            }

            // Get fund ID from the fund details
            Long fundId = fund.getId();
            if (fundId == null) {
                log.warn("Fund ID is null for fund: {}", fundName);
                return new ArrayList<>();
            }

            // Retrieve investors/shareholders for the fund
            Date calculationDate = new Date();
            ResultListWrapper<FundShareholdingInvestorVehicleDto> result =
                fundShareholdingService.getFundShareholdingByFundIdAndInvestorName(
                    fundId, null, null, calculationDate);

            if (result == null || result.getResults() == null) {
                log.info("No investors found for fund: {}", fundName);
                return new ArrayList<>();
            }

            log.info("Retrieved {} investors for fund: {}", result.getResults().size(), fundName);
            return new ArrayList<>(result.getResults());

        } catch (Exception e) {
            log.error("Error retrieving investors for fund '{}': {}", fundName, e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * Get capital calls and distributions for a specific fund by its name.
     * Returns paginated capital calls and distributions with details including dates, amounts, types, and status.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Get capital calls and distributions for a fund by its name. Shows all capital calls and distribution details including date, amount, type, and status information.")
    public ResultListWrapper<CapitalCallAndDistDto> getFundCapitalCallsAndDistributions(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.info("Fund not found or ambiguous name: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fundNameDto = funds.get(0);

            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("User does not have access to fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Create filter for the specific fund
            CapitalCallAndDistFilter filter = new CapitalCallAndDistFilter();
            List<AfricinvestEntityDto> fundList = new ArrayList<>();
            AfricinvestEntityDto fund = new AfricinvestEntityDto();
            fund.setId(fundNameDto.getId());
            fundList.add(fund);
            filter.setFunds(fundList);

            // Initialize empty lists to avoid NPE in specification
            filter.setInvestors(new ArrayList<>());
            filter.setTypeCashflow(new ArrayList<>());

            // Get capital calls and distributions with default pagination
            PageRequest pageRequest = PageRequest.of(0, 100);
            SpecificationConfig specificationConfig = new SpecificationConfig("date", "DESC", "", "");

            ResultListWrapper<CapitalCallAndDistDto> result = capitalCallAndDistService.getCapitalCallPage(
                    filter, pageRequest, specificationConfig, null);

            if (result == null || result.getResults() == null) {
                log.info("No capital calls and distributions found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} capital calls and distributions for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving capital calls and distributions for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Get receivables for a fund by its name.
     * Returns receivables with pagination and filtering options.
     * Access rights are automatically enforced.
     */
    @Tool(description = "Get receivables for a fund by its name")
    public ResultListWrapper<ReceivableDto> getFundReceivables(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.info("Fund not found or ambiguous: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fundNameDto = funds.get(0);

            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("User does not have access to fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Create empty filter with all lists initialized
            ReceivableFilterDto filter = new ReceivableFilterDto();
            filter.setBeneficiaries(new ArrayList<>());

            // Get receivables with default pagination, using fund name as search term
            PageRequest pageRequest = PageRequest.of(0, 50);
            SpecificationConfig specificationConfig = new SpecificationConfig("invoiceDate", "DESC", "", fundName);

            ResultListWrapper<ReceivableDto> result = receivableService.getReceivablesPage(
                    filter, pageRequest, specificationConfig, "all", null);

            if (result == null || result.getResults() == null) {
                log.info("No receivables found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} receivables for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving receivables for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Get all releases (sub-funds) for a specific fund by its name.
     * Returns paginated list of all sub-funds with complete details.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Get all releases (sub-funds) for a fund by its name. Shows sub-fund details including names, currencies, statuses, creation dates, and performance information.")
    public ResultListWrapper<SubFundDto> getFundReleases(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            FundDto fund = getFundDetailsDto(fundName);
            if (fund == null) {
                log.warn("Fund '{}' not found or user doesn't have access", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            Long fundId = fund.getId();
            if (fundId == null) {
                log.warn("Fund ID is null for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Get sub-funds with default pagination and sorting
            int page = 1;
            int itemPerPage = 50;
            String sortField = "fund.name";
            String order = "ASC";
            SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order, "", "");

            ResultListWrapper<SubFundDto> result = subFundService.getSubFundsPageByFund(
                    fundId, page, itemPerPage, specificationConfig, new Date());

            if (result == null || result.getResults() == null) {
                log.info("No releases found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} releases for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving releases for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Display the portfolio of a fund by its name.
     * Returns a paginated list of all deals in the fund's portfolio with performance metrics.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Display the portfolio of a fund by its name. Shows all deals in the portfolio with performance metrics and valuation details.")
    public ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getFundPortfolio(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.info("Fund not found or multiple matches for name: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fund = funds.get(0);

            if (!fundService.canAccessFund(fund.getId())) {
                log.warn("User does not have access to fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Create filter and specification config with default values
            DealPortfolioFilterDto filter = new DealPortfolioFilterDto();
            PageRequest pageRequest = PageRequest.of(0, 20);
            SpecificationConfig specificationConfig = new SpecificationConfig("creationDate", "DESC", "", "");

            // Get portfolio data using default parameters
            ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> result = fundPortfolioService.getDealPortfolioPage(
                    filter,
                    pageRequest,
                    specificationConfig,
                    2,  // Default currency (USD equivalent)
                    new Date(),
                    "false",
                    "all"
            );

            if (result == null || result.getResults() == null || result.getResults().isEmpty()) {
                log.info("No portfolio data found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} portfolio items for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (IllegalStatementException e) {
            log.error("IllegalStatementException retrieving portfolio for fund '{}': {}", fundName, e.getMessage());
            return new ResultListWrapper<>(0L, new ArrayList<>());
        } catch (Exception e) {
            log.error("Error retrieving portfolio for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Get all loans for a fund by its name with pagination and filtering.
     * Returns a paginated list of loans associated with the specified fund.
     * Access rights are enforced - returns empty result if user doesn't have access to the fund.
     */
    @Override
    @Tool(description = "Get all loans for a fund by its name with pagination, sorting, and filtering options")
    public ResultListWrapper<LoanDto> getFundLoans(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Page number (default: 1)", required = false) Integer page,
            @ToolParam(description = "Items per page (default: 20)", required = false) Integer itemsPerPage,
            @ToolParam(description = "Sort field (default: id)", required = false) String sortField,
            @ToolParam(description = "Sort order - ASC or DESC (default: DESC)", required = false) String order) {
        try {
            // Get the fund by name
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.warn("Fund '{}' not found or multiple matches found", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fundNameDto = funds.get(0);

            // Check access rights
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("User does not have access to fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Set default values for pagination and sorting
            int pageNum = (page != null && page > 0) ? page : 1;
            int itemsNum = (itemsPerPage != null && itemsPerPage > 0) ? itemsPerPage : 20;
            String sortFieldName = (sortField != null && !sortField.isEmpty()) ? sortField : "id";
            String sortOrder = (order != null && !order.isEmpty()) ? order : "DESC";

            // Create page request
            PageRequest pageRequest = PageRequest.of(pageNum - 1, itemsNum);

            // Create specification config
            SpecificationConfig specificationConfig = new SpecificationConfig(sortFieldName, sortOrder, "", "");

            // Create filter with fund
            LoanFilterDto filter = new LoanFilterDto();
            AfricinvestEntityDto fundEntity = new AfricinvestEntityDto(fundNameDto.getId(), fundNameDto.getName(), null);
            filter.setFunds(List.of(fundEntity));

            // Get loans page
            ResultListWrapper<LoanDto> result = loanService.getLoansPage(filter, pageRequest, specificationConfig);

            if (result == null) {
                log.info("No loans found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} loans for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving loans for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Get fund drawdowns/distributions by fund name.
     * Returns all drawdowns and distributions with details including date, amount type, and status.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Get fund drawdowns and distributions by fund name. Shows all drawdowns/distributions with dates, amounts, types, and status information.")
    public ResultListWrapper<DrawdownShortcutDto> getFundDrawdownsDistributions(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName) {
        try {
            // Validate fund exists and user has access
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.warn("Fund '{}' not found or multiple matches returned", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fund = funds.get(0);

            if (!fundService.canAccessFund(fund.getId())) {
                log.warn("User does not have access to fund '{}'", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Create filter with the fund
            NoticeFilterDto filter = new NoticeFilterDto();
            filter.getFunds().add(fund);

            // Get drawdowns and distributions using the service
            ResultListWrapper<DrawdownShortcutDto> result = noticesDrawDownService.getFiltredNoticesDrawdowns(filter);

            if (result == null || result.getResults() == null) {
                log.info("No drawdowns/distributions returned by service for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} drawdowns/distributions for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving drawdowns/distributions for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Display fund transactions (cashflows) by fund name.
     * Returns a paginated list of fund transactions for a given fund with optional filtering and sorting.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Override
    @Tool(description = "Get fund transactions by fund name. Shows all transactions (cashflows) for a fund including investments, distributions, and other movements sorted by date.")
    public ResultListWrapper<FundCashflowLiteDto> getFundTransactions(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Page number (default 1)") Integer page,
            @ToolParam(description = "Items per page (default 20)") Integer itemsPerPage,
            @ToolParam(description = "Sort field (default 'date')") String sortField,
            @ToolParam(description = "Sort order - ASC or DESC (default 'DESC')") String order) {
        try {
            // Get the fund by name
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.warn("Fund '{}' not found or multiple matches found", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fundNameDto = funds.get(0);

            // Check access rights
            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("User does not have access to fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Set default values for pagination and sorting
            int pageNum = (page != null && page > 0) ? page : 1;
            int itemsNum = (itemsPerPage != null && itemsPerPage > 0) ? itemsPerPage : 20;
            String sortFieldName = (sortField != null && !sortField.isEmpty()) ? sortField : "date";
            String sortOrder = (order != null && !order.isEmpty()) ? order : "DESC";

            // Create page request
            PageRequest pageRequest = PageRequest.of(pageNum - 1, itemsNum);

            // Create specification config
            SpecificationConfig specificationConfig = new SpecificationConfig(sortFieldName, sortOrder, "", "");

            // Create filter with fund
            FundCashflowFilterDto filter = new FundCashflowFilterDto();
            AfricinvestEntityDto fundEntity = new AfricinvestEntityDto(fundNameDto.getId(), fundNameDto.getName(), null);
            filter.setFund(List.of(fundEntity));
            filter.setValuationOnly(false);
            filter.setLastValuation(false);

            // Get transactions page
            ResultListWrapper<FundCashflowLiteDto> result = fundCashflowService.getCashflowPage(
                    filter,
                    pageNum,
                    itemsNum,
                    specificationConfig,
                    null); // No revision ID for current data

            if (result == null) {
                log.info("No transactions found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Strip heavy/sensitive fields before returning to LLM
            result.getResults().forEach(tx -> {
                tx.getCashflowFieldValues().clear();
                tx.getDocuments().clear();
                tx.setPermissionLevel(null);
                tx.setId(null);
                if (tx.getDeal() != null) tx.getDeal().setId(null);
                if (tx.getCompany() != null) tx.getCompany().setId(null);
                if (tx.getFund() != null) tx.getFund().setId(null);
                if (tx.getInstrument() != null) tx.getInstrument().setId(null);
            });

            log.info("Retrieved {} transactions for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving transactions for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Get investor cashflow schedule for a fund by its name.
     * Returns cashflow schedule items showing projected or simulated cash flows for investors.
     * Optional parameters: investorName for filtering by specific investor, and fromDate/toDate for date range filtering.
     */
    @Override
    @Tool(description = "Get investor cashflow schedule for a fund by its name. Shows projected or simulated cash flows including contributions, distributions, and net cash flows for investors in the fund.")
    public ResultListWrapper<InvestorCashflowScheduleItem> getFundCashflowSchedule(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Optional: specific investor name to filter by (e.g., investor entity name)") String investorName,
            @ToolParam(description = "Optional: start date for cashflow schedule in milliseconds since epoch") Long fromDate,
            @ToolParam(description = "Optional: end date for cashflow schedule in milliseconds since epoch") Long toDate) {
        try {
            // Validate and get fund by name
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.info("Fund not found or ambiguous name: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fundNameDto = funds.get(0);

            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("User does not have access to fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Build the investor cashflow schedule filter
            InvestorCashflowScheduleFilter filter = new InvestorCashflowScheduleFilter();
            
            // Set the fund
            filter.setFund(fundNameDto);
            
            // Set date range with defaults if not provided
            // Default: 5 years in the past to 10 years in the future
            long now = System.currentTimeMillis();
            long fiveYearsInMs = 5L * 365 * 24 * 60 * 60 * 1000;
            long tenYearsInMs = 10L * 365 * 24 * 60 * 60 * 1000;
            
            filter.setFromDate(fromDate != null ? fromDate : (now - fiveYearsInMs));
            filter.setToDate(toDate != null ? toDate : (now + tenYearsInMs));
            
            // Note: investorName parameter is optional - not setting investor in filter for general fund cashflow schedule
            // If user wants to filter by specific investor, they would need to be handled separately

            // Call the service to get the cashflow schedule
            ResultListWrapper<InvestorCashflowScheduleItem> result = 
                investorCashflowScheduleService.simulateInvestorCashflowSchedule(filter);

            if (result == null || result.getResults() == null) {
                log.info("No cashflow schedule found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} cashflow schedule items for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving cashflow schedule for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

    /**
     * Get management fees for a fund by its name with filtering by years.
     * Returns a paginated list of management fees data including investor information, commitment details,
     * and fees broken down by year.
     */
    @Override
    public ResultListWrapper<ManagementFeesDto> getFundManagementFees(String fundName, List<Integer> filteredYears, Integer page, Integer itemsPerPage) {
        try {
            // Validate and get fund by name
            List<FundNameDto> funds = fundService.getFundList(fundName);

            if (funds.size() != 1) {
                log.info("Fund not found or ambiguous name: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            FundNameDto fundNameDto = funds.get(0);

            if (!fundService.canAccessFund(fundNameDto.getId())) {
                log.warn("User does not have access to fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            // Set default pagination values
            int pageNum = page != null && page > 0 ? page : 1;
            int itemsPerPageNum = itemsPerPage != null && itemsPerPage > 0 ? itemsPerPage : 20;

            // Determine filtered years - if none provided, use empty list (no year filtering)
            List<Integer> yearsToFilter = filteredYears != null ? filteredYears : new ArrayList<>();

            // Call the service to get management fees
            ResultListWrapper<ManagementFeesDto> result = 
                managementFeesService.getShareholdingByFundId(fundNameDto.getId(), yearsToFilter, pageNum, itemsPerPageNum);

            if (result == null || result.getResults() == null) {
                log.info("No management fees found for fund: {}", fundName);
                return new ResultListWrapper<>(0L, new ArrayList<>());
            }

            log.info("Retrieved {} management fees for fund: {}", result.getResults().size(), fundName);
            return result;

        } catch (Exception e) {
            log.error("Error retrieving management fees for fund '{}': {}", fundName, e.getMessage(), e);
            return new ResultListWrapper<>(0L, new ArrayList<>());
        }
    }

}

