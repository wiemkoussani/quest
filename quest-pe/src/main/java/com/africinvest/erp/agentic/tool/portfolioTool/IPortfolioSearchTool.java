package com.africinvest.erp.agentic.tool.portfolioTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IPortfolioSearchTool {

    @Tool(description = """
            Call ONLY if the user mentions a sector filter. Never call otherwise.
            Returns the full list of valid sector names used in portfolio deals.
            Your job: pick the closest match to the user input from this list.
            Handles both typos and synonyms:
            - Typos: 'fincance' → 'Financial Services', 'agri' → 'Agriculture'
            - Synonyms: 'tech' → 'Technology', 'healthcare' → 'Health'
            Use your full language and world knowledge to find the best semantic match.
            If nothing is close enough in meaning, omit the sector in searchPortfolioDeals.
            """)
    List<String> getAllPortfolioSectors();

    @Tool(description = """
            Call ONLY if the user mentions a country filter. Never call otherwise.
            Returns the full list of valid country names used in portfolio deals.
            Your job: pick the closest match to the user input from this list.
            Handles both typos and synonyms:
            - Typos: 'tunsia' → 'Tunisia', 'morroco' → 'Morocco'
            - Synonyms: 'ivory coast' → 'Côte d'Ivoire', 'DRC' → 'Democratic Republic of the Congo'
            Use your full language and world knowledge to find the best semantic match.
            If nothing is close enough in meaning, omit the country in searchPortfolioDeals.
            """)
    List<String> getAllPortfolioCountries();

    @Tool(description = """
            Call ONLY if the user mentions an office filter. Never call otherwise.
            Returns the full list of valid office names used in portfolio deals.
            Your job: pick the closest match to the user input from this list.
            Handles both typos and synonyms.
            If nothing is close enough in meaning, omit the office in searchPortfolioDeals.
            """)
    List<String> getAllPortfolioOffices();

    @Tool(description = """
            Call ONLY if the user mentions an AfricInvest sector filter. Never call otherwise.
            Returns the full list of valid AfricInvest-specific sector names.
            Your job: pick the closest match to the user input from this list.
            If nothing is close enough in meaning, omit the africinvestSectors in searchPortfolioDeals.
            """)
    List<String> getAllPortfolioAfricinvestSectors();

    @Tool(description = """
            Filters portfolio deals based on what the user mentioned.
            
            RULE: At least one parameter must be non-null — never call this tool with everything null or empty.
            
            Extract EVERY value the user mentioned and pass it to the correct parameter.
            Examples:
              "deals in Tunisia"                           → countries=["Tunisia"]
              "fintech deals"                              → sectors=["fintech"]
              "deals invested between 2020 and 2022"       → startInvestDate="2020-01-01", endInvestDate="2022-12-31"
              "deals in Nigeria in agriculture"            → countries=["Nigeria"], sectors=["agriculture"]
              "deals exited after 2021"                    → startExitDate="2021-01-01"
              "deals from the Tunis office"                → offices=["Tunis"]
            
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
    ExplainableModelResponse<List<DealPortfolioWithPerformanceSimulationDto>> searchPortfolioDeals(

            @ToolParam(description = "List of sector names as mentioned by the user — omit if not mentioned", required = false)
            List<String> sectors,

            @ToolParam(description = "List of country names as mentioned by the user — omit if not mentioned", required = false)
            List<String> countries,

            @ToolParam(description = "List of office names as mentioned by the user — omit if not mentioned", required = false)
            List<String> offices,

            @ToolParam(description = "List of AfricInvest sector names as mentioned by the user — omit if not mentioned", required = false)
            List<String> africinvestSectors,

            @ToolParam(description = "Start investment date in yyyy-MM-dd format — omit if not mentioned", required = false)
            String startInvestDate,

            @ToolParam(description = "End investment date in yyyy-MM-dd format — omit if not mentioned", required = false)
            String endInvestDate,

            @ToolParam(description = "Start exit date in yyyy-MM-dd format — omit if not mentioned", required = false)
            String startExitDate,

            @ToolParam(description = "End exit date in yyyy-MM-dd format — omit if not mentioned", required = false)
            String endExitDate
    );

    // ── INTERNAL (non-tool) ──────────────────────────────────────────────────
    List<String> resolveDealNames(ExplainableModelResponse<?> response, List<String> dealNames);
}