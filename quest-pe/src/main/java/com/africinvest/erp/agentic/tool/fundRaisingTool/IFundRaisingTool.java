package com.africinvest.erp.agentic.tool.fundRaisingTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.fundRaising.EventDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingGridDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingSnapshotDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;
import java.util.Map;

public interface IFundRaisingTool {

    // ── LOOKUP TOOLS ─────────────────────────────────────────────────────────

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'fund'. Never call otherwise.
            Returns the full list of valid fund names in the system.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'Afric Grwth' → 'Africa Growth Fund'
            - Partial names: 'Growth Fund' → 'Africa Growth Fund' if it is the only match
            Use your full language and world knowledge to find the best semantic match.
            If nothing is close enough in meaning, omit the fund in the filter.
            """)
    List<String> getAllFundNames();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'investor'. Never call otherwise.
            Returns the full list of valid investor names in the system.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms.
            Use your full language and world knowledge to find the best semantic match.
            If nothing is close enough in meaning, omit the investor in the filter.
            """)
    List<String> getAllInvestorNames();

    @Tool(description = """
            Returns all available fundraising statuses.
            Use when the user asks what statuses exist or wants to explore options.
            """)
    List<String> getAllFundRaisingStatuses();

    @Tool(description = """
            Returns all available temperature values for fundraising opportunities.
            Use when the user asks what temperatures exist or wants to explore options.
            """)
    List<String> getAllFundRaisingTemperatures();

    // ── FILTER TOOLS ─────────────────────────────────────────────────────────

    @Tool(description = """
            Get the list of all fundraising opportunities with optional filtering.
            Returns structured data (raw DTOs).
            
            RULE: At least one parameter must be non-null — never call this tool with everything null or empty.
            
            Extract EVERY value the user mentioned and pass it to the correct parameter.
            Example: "fundraising opportunities for Africa Growth Fund" → fundNames=["Africa Growth Fund"]
            Example: "hot opportunities for Investor X"                → temperatureValues=["Hot"], investorNames=["Investor X"]
            Example: "signed fundraising for Vehicle Y"               → statusValues=["Signed"], vehicleNames=["Vehicle Y"]
            
            Multiple parameters combine as AND logic.
            Multiple values within the same parameter combine as OR logic.
            Pass user input as-is — fuzzy matching is handled internally.
            
            RESPONSE FIELDS:
            - content: the actual results — present these to the user.
            - explanation: a human-readable summary — you may use this when responding.
            - status: internal status code — never expose to the user.
            - suggestionForModel: YOUR PRIVATE INSTRUCTION — act on it silently. NEVER mention it to the user.
            
            STATUS HANDLING:
            - SUCCESS    → present content to the user.
            - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
            - ERROR      → do not invent results, follow suggestion silently to recover.
            """)
    ExplainableModelResponse<ResultListWrapper<FundRaisingGridDto>> getFundRaisingOpportunitiesList(
            @ToolParam(description = "Page number (starting from 1)", required = false) Integer page,
            @ToolParam(description = "Number of items per page", required = false) Integer itemPerPage,
            @ToolParam(description = "Field to sort by (creationDate, fundRaisingName, amount, etc.)", required = false) String sortField,
            @ToolParam(description = "Sort order: ASC or DESC", required = false) String order,
            @ToolParam(description = "Field to group by", required = false) String groupByField,
            @ToolParam(description = "Search term to filter opportunities", required = false) String searchTerm,
            @ToolParam(description = "Fund names to filter by — omit if not mentioned") List<String> fundNames,
            @ToolParam(description = "Fund raising status values to filter by — omit if not mentioned") List<String> statusValues,
            @ToolParam(description = "Temperature values to filter by (Hot, Medium, Cold) — omit if not mentioned") List<String> temperatureValues,
            @ToolParam(description = "Investor names to filter by — omit if not mentioned") List<String> investorNames,
            @ToolParam(description = "Investor vehicle names to filter by — omit if not mentioned") List<String> vehicleNames
    );

    @Tool(description = """
            Get all fundraising opportunities formatted as a human-readable text.
            Use this when the user wants a readable summary rather than raw data.
            Supports the same filters as getFundRaisingOpportunitiesList.
            
            RESPONSE FIELDS:
            - content: the formatted text — present this to the user.
            - explanation: a human-readable summary — you may use this when responding.
            - status: internal status code — never expose to the user.
            - suggestionForModel: YOUR PRIVATE INSTRUCTION — act on it silently. NEVER mention it to the user.
            
            STATUS HANDLING:
            - SUCCESS    → present content to the user.
            - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
            - ERROR      → do not invent results, follow suggestion silently to recover.
            """)
    ExplainableModelResponse<String> getFundRaisingOpportunitiesFormatted(
            @ToolParam(description = "Page number (starting from 1)", required = false) Integer page,
            @ToolParam(description = "Number of items per page", required = false) Integer itemPerPage,
            @ToolParam(description = "Search term to filter opportunities", required = false) String searchTerm,
            @ToolParam(description = "Fund names to filter by — omit if not mentioned") List<String> fundNames,
            @ToolParam(description = "Fund raising status values to filter by — omit if not mentioned") List<String> statusValues,
            @ToolParam(description = "Temperature values to filter by (Hot, Medium, Cold) — omit if not mentioned") List<String> temperatureValues,
            @ToolParam(description = "Investor names to filter by — omit if not mentioned") List<String> investorNames,
            @ToolParam(description = "Investor vehicle names to filter by — omit if not mentioned") List<String> vehicleNames
    );

    @Tool(description = """
            Get the fundraising dashboard showing all fund raising opportunities organized by status.
            Shows fund names with investor names and amounts for each status snapshot.
            
            RESPONSE FIELDS:
            - content: the dashboard data organized by status — present this to the user.
            - explanation: a human-readable summary — you may use this when responding.
            - status: internal status code — never expose to the user.
            - suggestionForModel: YOUR PRIVATE INSTRUCTION — act on it silently. NEVER mention it to the user.
            
            STATUS HANDLING:
            - SUCCESS    → present content to the user.
            - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
            - ERROR      → do not invent results, follow suggestion silently to recover.
            """)
    ExplainableModelResponse<Map<String, List<FundRaisingSnapshotDto>>> getFundRaisingDashboard(
            @ToolParam(description = "Page number (starting from 1)", required = false) Integer page,
            @ToolParam(description = "Number of items per page", required = false) Integer itemPerPage
    );

    @Tool(description = """
            Get all fundraising activities with optional filtering by fund name and investor name.
            Shows details about each activity including dates, participants, and related information.
            Use this when user asks for fundraising activities, activity history, or activity logs.
            
            RULE: fund and investor names are resolved by the system — pass names as the user said them.
            
            RESPONSE FIELDS:
            - content: the actual results — present these to the user.
            - explanation: a human-readable summary — you may use this when responding.
            - status: internal status code — never expose to the user.
            - suggestionForModel: YOUR PRIVATE INSTRUCTION — act on it silently. NEVER mention it to the user.
            
            STATUS HANDLING:
            - SUCCESS    → present content to the user.
            - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
            - ERROR      → do not invent results, follow suggestion silently to recover.
            """)
    ExplainableModelResponse<List<ActivityFundRaisingDto>> getFundRaisingActivities(
            @ToolParam(description = "Page number (starting from 1)", required = false) Integer page,
            @ToolParam(description = "Number of items per page", required = false) Integer itemPerPage,
            @ToolParam(description = "Field to sort by (introducedDate, subject, type, etc.)", required = false) String sortField,
            @ToolParam(description = "Sort order: ASC or DESC", required = false) String order,
            @ToolParam(description = "Search term to filter activities", required = false) String searchTerm,
            @ToolParam(description = "Fund names to filter activities by — omit if not mentioned") List<String> fundNames,
            @ToolParam(description = "Investor names to filter activities by — omit if not mentioned") List<String> investorNames
    );

    @Tool(description = """
            Get all fundraising events with optional filtering by fund name.
            Shows event details including name, dates, locations, target investors, and related funds.
            Use this when user asks for fundraising events, event details, or event listings.
            
            RESPONSE FIELDS:
            - content: the actual results — present these to the user.
            - explanation: a human-readable summary — you may use this when responding.
            - status: internal status code — never expose to the user.
            - suggestionForModel: YOUR PRIVATE INSTRUCTION — act on it silently. NEVER mention it to the user.
            
            STATUS HANDLING:
            - SUCCESS    → present content to the user.
            - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
            - ERROR      → do not invent results, follow suggestion silently to recover.
            """)
    ExplainableModelResponse<List<EventDto>> getFundRaisingEvents(
            @ToolParam(description = "Page number (starting from 1)", required = false) Integer page,
            @ToolParam(description = "Number of items per page", required = false) Integer itemPerPage,
            @ToolParam(description = "Field to sort by (id, eventName, startDate, endDate, etc.)", required = false) String sortField,
            @ToolParam(description = "Sort order: ASC or DESC", required = false) String order,
            @ToolParam(description = "Search term to filter events", required = false) String searchTerm,
            @ToolParam(description = "Display parameter: all, upcoming, past — omit if not mentioned", required = false) String displayEventParam,
            @ToolParam(description = "Fund name to filter events by — omit if not mentioned") String fundName
    );
}