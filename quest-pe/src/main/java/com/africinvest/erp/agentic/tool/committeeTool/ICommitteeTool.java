package com.africinvest.erp.agentic.tool.committeeTool;

import com.africinvest.erp.agentic.model.committee.CommitteeMeetingDetailsModelDTO;
import com.africinvest.erp.agentic.model.committee.CommitteeMeetingMiniModelDTO;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.signature.SignatureModelDTO;
import com.africinvest.erp.agentic.model.presenceForm.PresenceFormModelDTO;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.followUp.CommitteeFollowUpModelDTO;
import com.africinvest.erp.agentic.model.user.CommitteeParticipantModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;
public interface ICommitteeTool {

    @Tool(description = """
Returns ALL committee meetings as a summary list.
Use ONLY when the user explicitly asks to list or browse all committee meetings.
NEVER use this to look up a specific meeting — use filterCommittee instead.
""")
    List<CommitteeMeetingMiniModelDTO> getAllCommitteeList();

    @Tool(description = """
Returns detailed information for committee meetings matching the given criteria.
Use when the user asks for details about a specific meeting (type, deal, date).
All parameters are optional but at least one should be provided to narrow results.
""")
    ExplainableModelResponse<List<CommitteeMeetingDetailsModelDTO>> getCommitteeDetails(
            @ToolParam(description = "Committee types as mentioned by the user — omit if not mentioned",required = false) List<String> types,
            @ToolParam(description = "Deal names as mentioned by the user — omit if not mentioned", required = false) List <String> dealNames,
            @ToolParam(description = "Exact meeting date in yyyy-MM-dd format — omit if not mentioned. Does not support year-only or date range.", required = false) String date

    );

    @Tool(description = "Returns participants for committee meetings matching the given criteria based on what the user mentioned.")
    ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeParticipantModelDTO>>>> getCommitteeParticipants(
            @ToolParam(description = "Committee types as mentioned by the user — omit if not mentioned",required = false) List<String> types,
            @ToolParam(description = "Deal names as mentioned by the user — omit if not mentioned", required = false) List <String> dealNames,
            @ToolParam(description = "Exact meeting date in yyyy-MM-dd format — omit if not mentioned. Does not support year-only or date range.", required = false) String date
    );

    @Tool(description = "Returns documents attached to committee meetings matching the given criteria.")
    ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<DocumentModelDTO>>>> getCommitteeDocuments(
            @ToolParam(description = "Committee types as mentioned by the user — omit if not mentioned",required = false) List<String> types,
            @ToolParam(description = "Deal names as mentioned by the user — omit if not mentioned", required = false) List <String> dealNames,
            @ToolParam(description = "Exact meeting date in yyyy-MM-dd format — omit if not mentioned. Does not support year-only or date range.", required = false) String date
    );

    @Tool(description = "Returns follow-up tasks for committee meetings matching the given criteria.")
    ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeFollowUpModelDTO>>>> getCommitteeFollowUps(
            @ToolParam(description = "Committee types as mentioned by the user — omit if not mentioned",required = false) List<String> types,
            @ToolParam(description = "Deal names as mentioned by the user — omit if not mentioned", required = false) List <String> dealNames,
            @ToolParam(description = "Exact meeting date in yyyy-MM-dd format — omit if not mentioned. Does not support year-only or date range.", required = false) String date
    );

    @Tool(description = "Returns signature information for committee meetings matching the given criteria.")
    ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<SignatureModelDTO>>>> getCommitteeSignature(
            @ToolParam(description = "Committee types as mentioned by the user — omit if not mentioned",required = false) List<String> types,
            @ToolParam(description = "Deal names as mentioned by the user — omit if not mentioned", required = false) List <String> dealNames,
            @ToolParam(description = "Exact meeting date in yyyy-MM-dd format — omit if not mentioned. Does not support year-only or date range.", required = false) String date
    );

    @Tool(description = "Returns the presence form for committee meetings matching the given criteria.")
    ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<PresenceFormModelDTO>>>> getCommitteePresenceForm(
            @ToolParam(description = "Committee types as mentioned by the user — omit if not mentioned",required = false) List<String> types,
            @ToolParam(description = "Deal names as mentioned by the user — omit if not mentioned", required = false) List <String> dealNames,
            @ToolParam(description = "Exact meeting date in yyyy-MM-dd format — omit if not mentioned. Does not support year-only or date range.", required = false) String date
    );
}
