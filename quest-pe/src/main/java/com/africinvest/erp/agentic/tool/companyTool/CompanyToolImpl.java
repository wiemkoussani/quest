package com.africinvest.erp.agentic.tool.companyTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFilterCriteria;
import com.africinvest.erp.dto.company.CompanyAgentFinancialHighlights;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.dto.fund.ActionAgentDto;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Company.ICompanySummaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyToolImpl implements ICompanyTool {

    private final ICompanyService        companyService;
    private final ICompanySummaryService companySummaryService;
    private final CompanyMapper          companyMapper;
    private final ICompanySearchTool     companySearchTool;

    // ── DETAILS ───────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<CompanyAgentDto>> getCompanyDetails(String companyName) {
        log.info("[MODEL TOOL] getCompanyDetails called with companyName: '{}'", companyName);

        ExplainableModelResponse<List<CompanyAgentDto>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = companySearchTool.resolveCompanyNames(response, List.of(companyName));
        if (matchedNames == null) return response;

        List<CompanyAgentDto> results = matchedNames.stream()
                .map(companyService::getCompanyAgentDetails)
                .filter(dto -> dto != null)
                .toList();

        if (results.isEmpty()) {
            response.noResults("No company details found for: " + companyName, null);
            return response;
        }

        response.success(results, "Found: " + results.size() + " company/companies.");
        log.debug("[MODEL TOOL] {} company details fetched", results.size());
        return response;
    }

    // ── FINANCIALS ────────────────────────────────────────────────────────────

    @Override
    public ExplainableModelResponse<List<CompanyAgentFinancialHighlights>> getCompanyFinancials(String companyName) {
        log.info("[MODEL TOOL] getCompanyFinancials called with companyName: '{}'", companyName);

        ExplainableModelResponse<List<CompanyAgentFinancialHighlights>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = companySearchTool.resolveCompanyNames(response, List.of(companyName));
        if (matchedNames == null) return response;

        List<CompanyAgentFinancialHighlights> results = matchedNames.stream()
                .map(companyService::getCompanyAgentFinancials)
                .filter(dto -> dto != null)
                .toList();

        if (results.isEmpty()) {
            response.noResults("No financial data found for: " + companyName, null);
            return response;
        }

        response.success(results, "Found: " + results.size() + " company/companies.");
        log.debug("[MODEL TOOL] {} company financial highlights fetched", results.size());
        return response;
    }

    // ── DOCUMENTS ─────────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<DocumentDto>> getCompanyDocumentsByCompanyName(String companyName) {
        log.info("[MODEL TOOL] getCompanyDocumentsByCompanyName called with companyName: '{}'", companyName);

        ExplainableModelResponse<List<DocumentDto>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = companySearchTool.resolveCompanyNames(response, List.of(companyName));
        if (matchedNames == null) return response;

        List<DocumentDto> results = matchedNames.stream()
                .flatMap(name -> companySummaryService.getCompanyDocumentsByCompanyName(name).stream())
                .toList();

        response.success(results, "Found: " + results.size() + " document(s).");
        log.debug("[MODEL TOOL] {} documents fetched", results.size());
        return response;
    }

    // ── ACTIONS ───────────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<ActionAgentDto>> getCompanyActions(String companyName) {
        log.info("[MODEL TOOL] getCompanyActions called with companyName: '{}'", companyName);

        ExplainableModelResponse<List<ActionAgentDto>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = companySearchTool.resolveCompanyNames(response, List.of(companyName));
        if (matchedNames == null) return response;

        List<ActionAgentDto> results = matchedNames.stream()
                .flatMap(name -> companySummaryService.getCompanyActions(name).stream())
                .toList();

        response.success(results, "Found: " + results.size() + " action(s).");
        log.debug("[MODEL TOOL] {} actions fetched", results.size());
        return response;
    }

    // ── ACTIONS BY DATE ───────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<ActionAgentDto>> getCompanyActionsByDate(String companyName, String actionDate) {
        log.info("[MODEL TOOL] getCompanyActionsByDate called with companyName: '{}' and date: '{}'", companyName, actionDate);

        ExplainableModelResponse<List<ActionAgentDto>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = companySearchTool.resolveCompanyNames(response, List.of(companyName));
        if (matchedNames == null) return response;

        Date parsedDate = parseDate(actionDate);

        List<ActionAgentDto> results = matchedNames.stream()
                .flatMap(name -> companySummaryService.getCompanyActionsByDate(name, parsedDate).stream())
                .toList();

        response.success(results, "Found: " + results.size() + " action(s).");
        log.debug("[MODEL TOOL] {} actions by date fetched", results.size());
        return response;
    }

    // ── FOLLOW-UPS ────────────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    @Override
    public ExplainableModelResponse<List<FollowUpDto>> getCompanyFollowUps(String companyName) {
        log.info("[MODEL TOOL] getCompanyFollowUps called with companyName: '{}'", companyName);

        ExplainableModelResponse<List<FollowUpDto>> response = new ExplainableModelResponse<>();

        List<String> matchedNames = companySearchTool.resolveCompanyNames(response, List.of(companyName));
        if (matchedNames == null) return response;

        List<FollowUpDto> results = matchedNames.stream()
                .flatMap(name -> companySummaryService.getCompanyFollowUps(name).stream())
                .toList();

        response.success(results, "Found: " + results.size() + " follow-up(s).");
        log.debug("[MODEL TOOL] {} follow-ups fetched", results.size());
        return response;
    }

    // ── PRIVATE HELPERS ───────────────────────────────────────────────────────

    private Date parseDate(String date) {
        if (date == null || date.isBlank()) {
            return new Date();
        }
        List<SimpleDateFormat> formats = List.of(
                new SimpleDateFormat("yyyy-MM-dd"),
                new SimpleDateFormat("dd/MM/yyyy"),
                new SimpleDateFormat("dd MMM yyyy"),
                new SimpleDateFormat("MM/dd/yyyy")
        );
        for (SimpleDateFormat fmt : formats) {
            try {
                fmt.setLenient(false);
                return fmt.parse(date);
            } catch (ParseException ignored) {}
        }
        log.warn("Could not parse date '{}', defaulting to today", date);
        return new Date();
    }


    @Override
    public List<CompanyAgentDto> searchByName(String name) {
        CompanyAgentFilterCriteria filter = new CompanyAgentFilterCriteria();
        filter.setName(name);
        return companySummaryService.getCompanyAgentList(filter);
    }
}