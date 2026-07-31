package com.africinvest.erp.agentic.tool.committeeTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.committee.CommitteeFilterDto;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

public interface ICommitteeSearchTool {
    @Tool(description = """
    Filters committee meetings based on what the user mentioned.
    
    RULE: At least one parameter must be non-null — never call this tool with everything null or empty.
    RULE: Date must be provided in ISO format (yyyy-MM-dd) e.g. "2024-06-01". If the user provides only a year or a date range, do not call this tool and inform the user that only exact dates in yyyy-MM-dd format are supported.
    
    Extract EVERY value the user mentioned and pass it to the correct parameter.
    Example: "committees with deal abcd and fund jhi" → deals=["abcd"], funds=["jhi"]
    Example: "LA committees in portugal" → types=["LA"], locations=["portugal"]
    
    Multiple parameters combine as AND logic.
    Multiple values within the same parameter combine as OR logic.
    Pass user input as-is — fuzzy matching is handled internally.
    Never call lookup tools (getAllCommitteeAvailableDeals, getAllCommitteeTypes etc.) before this tool — resolution is handled internally.
    
    RESPONSE FIELDS:
    - content: the actual results — present these to the user.
    - explanation: a human-readable summary — you may use this when responding.
    - status: internal status code — never expose to the user.
    - suggestion: YOUR PRIVATE INSTRUCTION — act on it silently (e.g. call a specific tool next). NEVER mention, quote, or reference it to the user under any circumstance.
    
    STATUS HANDLING:
    - SUCCESS → present content to the user.
    - NO_RESULTS → tell the user nothing was found, then follow suggestion silently.
    - ERROR → do not invent results, follow suggestion silently to recover.
    """)
    ExplainableModelResponse filterCommittee(
            @ToolParam(description = "Committee types as mentioned by the user — omit if not mentioned", required = false)
            List<String> types,
            @ToolParam(description = "Deal names as mentioned by the user — omit if not mentioned", required = false)
            List<String> deals,
            @ToolParam(description = "Fund names as mentioned by the user — omit if not mentioned", required = false)
            List<String> funds,
            @ToolParam(description = "Exact meeting date (day/month/year) — omit if not mentioned. Does not support year-only or date range — if the user provides only a year or a range, do not call this tool, inform the user that only exact dates are supported.", required = false)
            Date date,
            @ToolParam(description = "Meeting locations(can be countries or cities...) as mentioned by the user — omit if not mentioned", required = false)
            List<String> locations,
            @ToolParam(description = "Participant full names as mentioned by the user — omit if not mentioned", required = false)
            List<String> participants
    );

    CommitteeFilterDto fuzzyMatchFilter(@NotNull ExplainableModelResponse<?> response,
                                        List<String> types,
                                        List<String> deals,
                                        List<String> funds,
                                        Date date,
                                        List<String> locations,
                                        List<String> participants);

    @Tool(description = "Returns all available committee types. Use when the user asks what types exist or wants to explore options.")
    List<ParameterModelDTO> getAllCommitteeTypes();

    @Tool(description = "Returns all available deal names. Use when the user asks what deals exist or wants to explore options.")
    List<String> getAllCommitteeAvailableDeals();

    @Tool(description = "Returns all available fund names. Use when the user asks what funds exist or wants to explore options.")
    List<String> getAllCommitteeAvailableFunds();

    @Tool(description = "Returns all available meeting locations. Use when the user asks what locations exist or wants to explore options.")
    List<ParameterModelDTO> getAllCommitteeAvailableLocations();

    @Tool(description = "Returns all available participant names. Use when the user asks what participants exist or wants to explore options.")
    List<String> getAllCommitteeAvailableParticipants();
}