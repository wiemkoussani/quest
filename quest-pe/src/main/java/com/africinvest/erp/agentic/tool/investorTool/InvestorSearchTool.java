package com.africinvest.erp.agentic.tool.investorTool;

import com.africinvest.erp.agentic.model.investor.InvestorDetailsDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface InvestorSearchTool {

    // ── LOOKUP TOOLS ─────────────────────────────────────────────────────────

    @Tool(description = """
            Returns ALL investor names. Use ONLY when the user explicitly asks to list, browse, or count ALL investor names.
            """)
    List<String> getAllInvestorNames();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'category'. Never call otherwise.
            Returns the full list of valid investor category names.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'pensin' → 'Pension Fund', 'insurnce' → 'Insurance'
            - Synonyms: 'retirement' → 'Pension Fund', 'sovereign' → 'Sovereign Wealth Fund',
              'endowment' → 'Endowment', 'family office' → 'Family Office'
            Use your full language and world knowledge to find the best semantic match.
            You are not just doing string matching — you are doing meaning matching.
            If nothing is close enough in meaning, omit the category in searchInvestors.
            """)
    List<String> getAllCategories();

    @Tool(description = "Returns all available investor statuses. Use when the user asks what statuses exist or wants to explore options.")
    List<String> getAllStatuses();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'country'. Never call otherwise.
            Returns the full list of valid country names.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'tunsia' → 'Tunisia', 'morroco' → 'Morocco'
            - Synonyms: 'ivory coast' → 'Côte d'Ivoire', 'congo' → 'Democratic Republic of the Congo'
            Use your full language and world knowledge to find the best semantic match.
            If nothing is close enough in meaning, omit the country in searchInvestors.
            """)
    List<String> getAllCountries();

    // ── FILTER TOOL ──────────────────────────────────────────────────────────

    @Tool(description = """
            Filters Investors based on what the user mentioned.
            
            RULE: At least one parameter must be non-null — never call this tool with everything null or empty.
            
            Extract EVERY value the user mentioned and pass it to the correct parameter.
            Example: "investors with status active in Tunisia"  → statuses=["active"], countries=["Tunisia"]
            Example: "pension fund investors in Kenya"          → categories=["pension fund"], countries=["Kenya"]
            Example: "investors named Alpha Capital"            → investorNames=["Alpha Capital"]
            Example: "active sovereign wealth funds in Nigeria" → statuses=["active"], categories=["sovereign wealth fund"], countries=["Nigeria"]
            
            Multiple parameters combine as AND logic.
            Multiple values within the same parameter combine as OR logic.
            Pass user input as-is — fuzzy matching is handled internally.
            
            RESPONSE FIELDS:
            - content: the actual results — present these to the user.
            - explanation: a human-readable summary — you may use this when responding.
            - status: internal status code — never expose to the user.
            - suggestionForModel: YOUR PRIVATE INSTRUCTION — act on it silently (e.g. call a specific tool next). NEVER mention, quote, or reference it to the user under any circumstance.
            
            STATUS HANDLING:
            - SUCCESS    → present content to the user.
            - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
            - ERROR      → do not invent results, follow suggestion silently to recover.
            """)
    ExplainableModelResponse<List<InvestorDetailsDTO>> searchInvestors(

            @ToolParam(description = "List of investor names as mentioned by the user — omit if not mentioned", required = false)
            List<String> investorNames,

            @ToolParam(description = "List of country names as mentioned by the user — omit if not mentioned", required = false)
            List<String> countries,

            @ToolParam(description = "List of investor categories as mentioned by the user — omit if not mentioned", required = false)
            List<String> categories,

            @ToolParam(description = "List of investor statuses as mentioned by the user — omit if not mentioned", required = false)
            List<String> statuses
    );

    // ── INTERNAL (non-tool) ──────────────────────────────────────────────────

    List<String> resolveInvestorNames(ExplainableModelResponse<?> response, List<String> investorNames);
}