package com.africinvest.erp.agentic.tool.companyTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface ICompanySearchTool {

    // ── LOOKUP TOOLS ─────────────────────────────────────────────────────────

    @Tool(description = """
            Returns ALL company names. Use ONLY when the user explicitly asks to list, browse, or count ALL company names.
            """)
    List<String> getAllCompanyNames();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'category'. Never call otherwise.
            Returns the full list of valid company category names.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'deel' → 'DEAL', 'invstr' → 'INVESTOR'
            - Synonyms: 'portfolio company' → 'DEAL', 'co-investor' → 'INVESTOR',
              'grant recipient' → 'GRANT', 'other entity' → 'OTHER'
            Use your full language and world knowledge to find the best semantic match.
            If nothing is close enough in meaning, omit the category in searchCompanies.
            """)
    List<String> getAllCompanyCategories();

    @Tool(description = """
            Returns all available company dynamic statuses.
            Use when the user asks what statuses exist or wants to explore options.
            """)
    List<String> getAllCompanyStatuses();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'country'. Never call otherwise.
            Returns the full list of valid country names.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'tunsia' → 'Tunisia', 'morroco' → 'Morocco'
            - Synonyms: 'ivory coast' → 'Côte d'Ivoire', 'congo' → 'Democratic Republic of the Congo'
            Use your full language and world knowledge to find the best semantic match.
            If nothing is close enough in meaning, omit the country in searchCompanies.
            """)
    List<String> getAllCompanyCountries();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'sector'. Never call otherwise.
            Returns the full list of valid sector names used across companies.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'agri' → 'Agriculture', 'fince' → 'Finance'
            - Synonyms: 'tech' → 'Technology', 'health' → 'Healthcare'
            NOTE: Matching is substring-based — 'Culture' matches 'Culture/Media' but NOT 'Agriculture'.
            If nothing is close enough in meaning, omit the sector in searchCompanies.
            """)
    List<String> getAllCompanySectors();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'owner'. Never call otherwise.
            Returns the full list of valid owner full names (users in the system).
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'Jon Smith' → 'John Smith'
            - Partial names: 'Smith' → 'John Smith' if it is the only match
            If nothing is close enough in meaning, omit the owner in searchCompanies.
            """)
    List<String> getAllCompanyOwners();

    @Tool(description = """
            Call ONLY if mentionedFilters contains 'office'. Never call otherwise.
            Returns the full list of valid office names.
            Your job: pick the closest match to the user input from this list.
            This includes BOTH typos AND synonyms:
            - Typos: 'Nairo' → 'Nairobi'
            If nothing is close enough in meaning, omit the office in searchCompanies.
            """)
    List<String> getAllCompanyOffices();

    // ── FILTER TOOL ──────────────────────────────────────────────────────────

    @Tool(description = """
            Filters Companies based on what the user mentioned.
            
            RULE: At least one parameter must be non-null — never call this tool with everything null or empty.
            
            Extract EVERY value the user mentioned and pass it to the correct parameter.
            Example: "IN_PORTFOLIO companies in Tunisia"
                → statuses=["IN_PORTFOLIO"], countries=["Tunisia"]
            Example: "DEAL companies in the Agriculture sector"
                → categories=["DEAL"], sectors=["Agriculture"]
            Example: "companies named Alpha Capital"
                → companyNames=["Alpha Capital"]
            Example: "IN_PORTFOLIO INVESTOR companies in Nigeria owned by John"
                → statuses=["IN_PORTFOLIO"], categories=["INVESTOR"], countries=["Nigeria"], owners=["John"]
            Example: "companies in the Nairobi office linked to Fund X"
                → offices=["Nairobi"], linkedEntities=["Fund X"]
            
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
    ExplainableModelResponse<List<CompanyAgentDto>> searchCompanies(

            @ToolParam(description = "List of company names as mentioned by the user — omit if not mentioned", required = false)
            List<String> companyNames,

            @ToolParam(description = "List of country names as mentioned by the user — omit if not mentioned", required = false)
            List<String> countries,

            @ToolParam(description = "List of company categories (DEAL, INVESTOR, COMPANY, CONTACT, OTHER, GRANT) — omit if not mentioned", required = false)
            List<String> categories,

            @ToolParam(description = "List of company dynamic statuses (IDENTIFIED, PIPELINE, IN_PORTFOLIO, EXITED, NONE) — omit if not mentioned", required = false)
            List<String> statuses,

            @ToolParam(description = "List of sector names as mentioned by the user — omit if not mentioned", required = false)
            List<String> sectors,

            @ToolParam(description = "List of owner full names as mentioned by the user — omit if not mentioned", required = false)
            List<String> owners,

            @ToolParam(description = "List of office names as mentioned by the user — omit if not mentioned", required = false)
            List<String> offices,

            @ToolParam(description = "List of linked entity names as mentioned by the user — omit if not mentioned", required = false)
            List<String> linkedEntities
    );

    // ── INTERNAL (non-tool) ──────────────────────────────────────────────────

    List<String> resolveCompanyNames(ExplainableModelResponse<?> response, List<String> companyNames);
}