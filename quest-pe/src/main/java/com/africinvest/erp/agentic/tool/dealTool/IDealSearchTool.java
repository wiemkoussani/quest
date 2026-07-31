package com.africinvest.erp.agentic.tool.dealTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.deal.DealMiniModelDTO;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IDealSearchTool {


    //// ── STEP 1: intent extraction ─────────────────────────────────
//
//    // ── STEP 2b: sector loader ────────────────────────────────────
    @Tool(description = """
                    Call ONLY if mentionedFilters contains 'sector'. Never call otherwise.
                    Returns the full list of valid sector names.
                    Your job: pick the closest match to rawSector from this list.
                    This includes BOTH typos AND synonyms:
                    - Typos: 'tchnology' → 'Technology', 'helth' → 'Healthcare'
                    - Synonyms and related words: 'building' → 'Construction', 'tech' → 'Technology',
                      'health' → 'Healthcare', 'bank' → 'Financial Services', 'farm' → 'Agriculture',
                      'energy' → 'Oil & Gas' or 'Energy' (pick closest), 'school' → 'Education'
                    Use your full language and world knowledge to find the best semantic match.
                    You are not just doing string matching — you are doing meaning matching.
                    If nothing is close enough in meaning, use null in searchDeals.
            """)
    List<String> getAllSectors();
//
    @Tool(description = "Returns all available funds. Use when the user asks what funds exist or wants to explore options.")
    List<String> getAllFunds();

    @Tool(description = "Returns all available status. Use when the user asks what status exist or wants to explore options.")
    List<String> getAllStatuses();

    @Tool(description = "Returns all available deal investment types. Use when the user asks what types exist or wants to explore options.")
    List<ParameterModelDTO> getAllDealInvestmentTypes();

//    // ── STEP 2e: company loader ───────────────────────────────────
    @Tool(description = "Returns all available companies. Use when the user asks what companies exist or wants to explore options.")
    List<String> getAllCompanies();

    @Tool(description = """
            Returns ALL deal names. Use ONLY when the user explicitly asks to list, browse, or count ALL deal names.
            """)
    List<String> getAllDealNames();

    @Tool(description = """
    Returns ALL active deals. Use this when the user asks for active deals
    without any other filter (no country, fund, sector, etc.).
    Prefer this over filterDeals when 'active' is the ONLY criterion.
    """)
    List<String> getAllActiveDealNames();

    @Tool(description = """
    Returns ALL dead deals. Use this when the user asks for dead deals
    without any other filter (no country, fund, sector, etc.).
    Prefer this over filterDeals when 'dead' is the ONLY criterion.
    """)
    List<String> getAllDeadDealNames();


    @Tool(description = """
    Filters Deals based on what the user mentioned.
    
    RULE: At least one parameter must be non-null — never call this tool with everything null or empty.
    
    Extract EVERY value the user mentioned and pass it to the correct parameter.
    Example: "deals with status abcd and fund jhi" → statuses=["abcd"], funds=["jhi"]
    Example: "Initial Investement deals in portugal" → types=["Initial Investement"], countries=["portugal"]
    
    Multiple parameters combine as AND logic.
    Multiple values within the same parameter combine as OR logic.
    Pass user input as-is — fuzzy matching is handled internally.
    
    RESPONSE FIELDS:
    - content: the actual results — present these to the user.
    - explanation: a human-readable summary — you may use this when responding.
    - status: internal status code — never expose to the user.
    - suggestionForModel: YOUR PRIVATE INSTRUCTION — act on it silently (e.g. call a specific tool next). NEVER mention, quote, or reference it to the user under any circumstance.
    
    STATUS HANDLING:
    - SUCCESS → present content to the user.
    - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
    - ERROR → do not invent results, follow suggestion silently to recover.
    """)
    ExplainableModelResponse<List<DealMiniModelDTO>> filterDeals(

            @ToolParam(description = "List of Deal names as mentioned by the user — omit if not mentioned", required = false)
            List<String> dealNames,
            @ToolParam(description = "List of Related company names as mentioned by the user — omit if not mentioned", required = false)
            List<String> companies,
            @ToolParam(description = "List of Related fund names as mentioned by the user — omit if not mentioned", required = false)
            List<String> funds,
            @ToolParam(description = "Exact countries strings returned by getAllCountries .", required = false)
            List<String> countries,
            @ToolParam(description = "List of deal investment types as mentioned by the user — omit if not mentioned", required = false)
            List<String> dealTypes,
            @ToolParam(description = "List of status as mentioned by the user — omit if not mentioned", required = false)
            List<String> statuses,
            @ToolParam(description = "List of sector names as mentioned by the user — omit if not mentioned", required = false)
            List<String> sectors,
            @ToolParam(description = """
    Filter deals by lifecycle state. Accepted values:
    - "active"  → only active deals
    - "dead"    → only dead/closed deals
    - "all"     → no filter (default, omit if user didn't mention it)
    Omit this parameter entirely if the user didn't specify a state.
    """, required = false)
            String dealState
    );

    List<String> resolveDealNames(ExplainableModelResponse<?> response, List<String> deals);
}
