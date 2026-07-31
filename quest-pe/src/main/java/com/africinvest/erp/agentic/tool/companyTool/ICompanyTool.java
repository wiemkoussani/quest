package com.africinvest.erp.agentic.tool.companyTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFinancialHighlights;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.dto.fund.ActionAgentDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface ICompanyTool {

    @Tool(description = """
    Returns the full profile of a specific company.
    Trigger: user asks about identity, background or profile-level data of a company.
    Covers: general info (name, sector, type, currency, description, website, status),
    full address (street, city, state, zip, country), company sectors, and company owners.
    For financial data (revenue, EBITDA, net income, assets), use getCompanyFinancials() separately.
    Prerequisite: call resolveCompanyNames first to resolve the exact company name.
    """)
    ExplainableModelResponse<List<CompanyAgentDto>> getCompanyDetails(
            @ToolParam(description = "Exact company name as returned by resolveCompanyNames")
            String companyName
    );

    @Tool(description = """
    Returns financial performance metrics for a specific company.
    Trigger: user asks about any financial figure, profitability, balance sheet or capital structure.
    Covers: revenue, turnover, EBITDA, net income, total assets, net debt, equity,
    net equity, and number of board seats.
    IMPORTANT: If content is null, the company exists but has NO financial data — say so.
    Prerequisite: call resolveCompanyNames first to resolve the exact company name.
    """)
    ExplainableModelResponse<List<CompanyAgentFinancialHighlights>> getCompanyFinancials(
            @ToolParam(description = "Exact company name as returned by resolveCompanyNames")
            String companyName
    );

    @Tool(description = """
    Returns all documents and files associated with a specific company,
    such as contracts, approvals and reports.
    Trigger: user asks to see, list or retrieve documents, files or attachments for a company.
    Examples: 'show documents for ABC', 'what files does XYZ have', 'list attachments of Alpha'.
    Prerequisite: call resolveCompanyNames first to resolve the exact company name.
    """)
    ExplainableModelResponse<List<DocumentDto>> getCompanyDocumentsByCompanyName(
            @ToolParam(description = "Exact company name as returned by resolveCompanyNames")
            String companyName
    );

    @Tool(description = """
    Returns all actions logged for a specific company.
    Trigger: user asks about actions, board decisions or company activity log.
    Examples: 'show actions for ABC', 'what actions were logged for XYZ'.
    Prerequisite: call resolveCompanyNames first to resolve the exact company name.
    """)
    ExplainableModelResponse<List<ActionAgentDto>> getCompanyActions(
            @ToolParam(description = "Exact company name as returned by resolveCompanyNames")
            String companyName
    );

    @Tool(description = """
    Returns all actions logged for a specific company filtered by a specific date.
    Trigger: user asks about actions on a specific date for a company.
    Examples: 'show actions for ABC on 2023-12-31', 'what happened at XYZ on 01/01/2024'.
    Date must be passed in yyyy-MM-dd format.
    Prerequisite: call resolveCompanyNames first to resolve the exact company name.
    """)
    ExplainableModelResponse<List<ActionAgentDto>> getCompanyActionsByDate(
            @ToolParam(description = "Exact company name as returned by resolveCompanyNames")
            String companyName,
            @ToolParam(description = "Action date in yyyy-MM-dd format")
            String actionDate
    );

    @Tool(description = """
    Returns all follow-ups linked to a specific company.
    Trigger: user asks about follow-ups, pending actions, next steps or CRM follow-up history for a company.
    Examples: 'show follow-ups for ABC', 'any pending follow-ups for XYZ', 'follow-up history of Alpha'.
    Prerequisite: call resolveCompanyNames first to resolve the exact company name.
    """)
    ExplainableModelResponse<List<FollowUpDto>> getCompanyFollowUps(
            @ToolParam(description = "Exact company name as returned by resolveCompanyNames")
            String companyName
    );

    @Tool(description = "Search companies by name only")
    List<CompanyAgentDto> searchByName(
            @ToolParam(description = "partial name to match") String name
    );
}