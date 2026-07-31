package com.africinvest.erp.agentic.tool.dealTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.deal.ActivityDealModelDTO;
import com.africinvest.erp.agentic.model.deal.AffiliateDealModelDTO;
import com.africinvest.erp.agentic.model.deal.ESGActionPlanModelDTO;
import com.africinvest.erp.agentic.model.deal.RevisionModelDTO;
import com.africinvest.erp.agentic.model.deal.ChecklistDetailModelDTO;
import com.africinvest.erp.agentic.model.deal.CommitteeMeetingModelDTO;
import com.africinvest.erp.agentic.model.deal.GovernanceViewModelDTO;
import com.africinvest.erp.agentic.model.deal.FeesModelDTO;
import com.africinvest.erp.agentic.model.deal.CoInvestorModelDTO;
import com.africinvest.erp.agentic.model.deal.MeetingModelDTO;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.agentic.model.deal.OverviewIcApprovalModelDTO;
import com.africinvest.erp.agentic.model.deal.OverviewMainTermsModelDTO;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.deal.InstrumentModelDTO;
import com.africinvest.erp.agentic.model.deal.FollowUpSummaryModelDTO;
import com.africinvest.erp.agentic.model.deal.PostModelDTO;
import com.africinvest.erp.agentic.model.deal.ActionModelDTO;
import com.africinvest.erp.agentic.model.deal.ImpactDataModelDTO;
import com.africinvest.erp.agentic.model.deal.ShareholdingModelDTO;
import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.agentic.model.deal.ProcessInstanceSummaryModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

public interface IDealTool {


    @Tool(name = "getDealDetailsByName", description = """
            Retrieve detailed information about a specific deal by its exact name.
            Use this tool ONLY when the user explicitly asks for details, specifics, or information about a particular deal.
            
            Details returned include:
            - Basic info: deal name, company, fund
            - Financial: total deal size
            - Classification: operation type, investment type
            - Status: deal status, whether the deal is dead or on hold
            """)
    ExplainableModelResponse<List<DealDetailsModelDTO>> getDealDetails(
            @NotNull @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );


    @Tool(description = """
            Compare two deals side by side. Use this when the user asks to compare, contrast, or choose between
            two named deals (compare X and Y, X vs Y, which is better, difference between).
            Do NOT call getDealDetails twice — use this tool instead.
            Fetch full details for both deals and return them side by side so you can compare them \
            and recommend which is the better investment opportunity. \
            Analyze financial metrics (EBITDA, revenue, equity, valuation multiples), \
            risk profile (country risk, sector, deal stage), strategic fit (investment thesis, impact, fund alignment), \
            deal maturity (IC approval, documentation), and overall attractiveness. \
            Conclude with a clear recommendation of which deal is better and why.
            """)
    List<DealDetailsDto> compareDealsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealNameA,
            @ToolParam(description = "Required deal name as mentioned by the user") String dealNameB
    );

    @Tool(description = """
        Return the AI-generated insight for a specific deal.
        Use this tool when the user asks for: insights, analysis, AI opinion, summary, or assessment of a deal.
        """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, String>>> getDealAiInsightByName(
            @NotNull @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return key metric information for a deal.""")
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealMetricInfoModelDTO>>> getDealMetricInfoByName(
            @NotNull @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //--------dealteam-------
    @Tool(description = """
            Return the dynamic deal team for a deal by name.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<TeamMemberModelDTO>>>> getDynamicDealTeamByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the team revision history for a deal by name.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<RevisionModelDTO>>>> getDealTeamRevisionsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //-----------process---------------
    @Tool(description = """
        Return standard/ exceptional/ all processes for a deal by name, filtered by process type(true/ false/ null).
        If multiple deals share the same name, full deal details are returned for each one instead.
        """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ProcessInstanceSummaryModelDTO>>>> getDealProcessesByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName,
            @ToolParam(description = "Process type filter: true for standard processes, false for exceptional processes, null for all processes") Boolean standard
    );

    //-----------instruments----------
    @Tool(description = """
            Return all financial instruments of the company related to a given deal.
            For each instrument show exactly: company name, issue date, name, type, currency, short code, comments and attachments.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<InstrumentModelDTO>>>> getDealCompanyInstrumentsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //------------------fees---------
    @Tool(description = """
            Return all fees linked to a given deal.
            For each fee show exactly: advisor name, scope of services, classification, final budget, paid, amount to be invoiced, and to.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<FeesModelDTO>>>> getDealFeesByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //---------------followup---------------
    @Tool(description = """
            Return the follow-up list for a deal by name.
            For each follow-up show exactly: name, description, due date, and status.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<FollowUpSummaryModelDTO>>>> getDealFollowUpsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //----------------financial+metric---------------

    @Tool(description = """
    Return deal metrics by category. Categories: 'Financial', 'Impact Data', 'Operating Metrics', 'Risk'.
    For each period identifier (e.g. 1Q.2024, CY.1M.2025), show the metric label and its value.
    If category is omitted or 'all', returns all categories.
    If multiple deals share the same name, full deal details are returned for each one instead.
    Only show metrics that have a non-null value.
    If a category has no data, it will be omitted from results.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, String>>> getDealMetricsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName,
            @ToolParam(description = "Category: 'Financial', 'Impact Data', 'Operating Metrics', 'Risk', or 'all' (optional, defaults to 'all')")
            String category
    );

    //--------------------------esg-------------
    @Tool(description = """
            Return the ESG fiche (snapshot) for a deal by name.
            Shows ESG ratings, scores, and assessment data.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, FicheESGModelDTO>>> getDealEsgFicheByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );



    @Tool(description = """
            Return the ESG impact data for a deal by name.
            For each impact entry show all available fields.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ImpactDataModelDTO>>>> getDealImpactDataByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );



    //---------------value_creation_plan---------
    @Tool(description = """
    Return the value creation action plans for a deal by name.
    If the user asks for ESG value creation plan, return only ESG action plans.
    Otherwise, return all action plans (both ESG and OTHER).
    For each action plan show: category, performance standard, priority, recommended action, responsible category, status, planned start date, planned end date.
    If multiple deals share the same name, full deal details are returned for each one instead.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ESGActionPlanModelDTO>>>> getDealValueCreationPlanByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName,
            @ToolParam(description = "Optional: 'ESG' if user specifically asks for ESG value creation plan, otherwise leave empty")
             String category
    );
    //----------committee----------
    @Tool(description = """
            Return the committee meetings for a deal by name.
            For each committee show: type, fund, deal, date, location.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<CommitteeMeetingModelDTO>>>> getDealCommitteePageByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //--------------profile--------------
    @Tool(description = """
            Return potential co-investors linked to a specific deal by name.
            For each co-investor show exactly: name, deal currency, amount, instrument, and sourced by.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, Set<CoInvestorModelDTO>>>> getDealPotentialCoInvestorsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return deals related to the same company and follow-on deals for a deal by name.
            The response has two sections: 'deals' (same company) and 'followOnDeals'.
            For each deal show ONLY: fund name (funds[0].name), status (dealStatus), and total deal size (totalDealSize.parsedValue).
            Show each deal ONCE only. Do not repeat entries. Do not show sub-fund details or nested investment data.
            Display numeric values in full format (e.g. 20,000,000 not 2.0E7).
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, RelatedDealsModelDTO>>> getDealRelatedDealsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the full stakeholders view for a deal by name.
            Shows: deal sources, stakeholders grouped by role (Other Stakeholders, Bank, DAF, Consultant, etc.),
            and committee members (Board of Directors, Audit committee, etc.) with name, representing, start date, end date.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<StakeholdersByRoleModelDTO>>>> getDealStakeholdersByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the ongoing and validated workflow requests for a deal by name.
            For ongoing requests show: requested status, date, applicant.
            For validated requests show: requested status, date, applicant.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowDetailsWrapperModelDTO>>> getDealWorkflowDetailsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
        Returns a list of deals matching the given name — multiple deals can share the same name, treat each as independent.
        Each element contains:
          - dealDetails: deal details to distinguish deals with the same name
          - workflowHistory.orderedStatuses: ordered workflow phases for this deal
          - workflowHistory.statusTransitionHistory: { phaseName → date } when each phase was reached
        Never merge results across deals. Present each deal separately by details.
        """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealWorkflowHistoryModelDTO>>> getDealHistoryByName(
            @ToolParam(description = "Required deal name as mentioned by the user")
            String dealName
    );

@Tool(description = """
    Return documents for a deal by name.
    If the user asks for ESG documents specifically, return only ESG documents.
    Otherwise, return all documents.
    If multiple deals share the same name, full deal details are returned for each one instead.
    For each document show: name, description, category, year, upload date.
    """)
ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>>> getDealDocumentsByName(
        @ToolParam(description = "Required deal name as mentioned by the user") String dealName,
        @ToolParam(description = "Optional: 'ESG' if user specifically asks for ESG documents, otherwise leave empty")
         String documentType
);

    @Tool(description = """
    Return shareholders and governance documents for a deal by name.
    If multiple deals share the same name, full deal details are returned for each one instead.
    For each document show: name, description, category, year, upload date.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<DocumentModelDTO>>>> getDealShareholdersDocumentsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the meetings for a deal by name.
            For each meeting show all available fields.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<MeetingModelDTO>>>> getDealProfileMeetingsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the actions and next steps for a deal by name.
            For each action show all available fields.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ActionModelDTO>>>> getDealActionsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the activities for a deal by name.
            For each activity show: date, external participants, internal participants, related to, type, subject, notes.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ActivityDealModelDTO>>>> getDealActivitiesByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the complete shareholding information for a deal by name.
            Shows shareholding statistics: share capital, total number of shares, nominal value in LCY, remaining number of shares.
            Also shows the list of shareholders with all their details.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, ShareholdingModelDTO>>> getDealShareholdingByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the affiliates (group legal structure) for a deal by name.
            For each affiliate show all available fields.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<AffiliateDealModelDTO>>>> getDealAffiliatesByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the governance committee members for a deal by name.
            Shows Board of Directors, Audit committee, Remuneration committee, Investment Committee, Other Committee members.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, GovernanceViewModelDTO>>> getDealGovernanceByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //--------------checklist-----------
    @Tool(description = """
            Return the checklists for a deal by name.
            For each checklist show: name, description, submission time, and detailed sections with fields.
            Each section contains fields with label, type, value, comment (for yes/no items), and uploaded document names.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<ChecklistDetailModelDTO>>>> getDealChecklistsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the complete deal profile for a deal by name.
            Shows: development stage, single or multi country investment, countries of operation,
            deal sources, allocation criteria, operation type, source type,
            deal currency, exchange rate, ticket size (FCY and LCY),
            total transaction size (FCY and LCY), range, deal owner, office in charge, fund in charge.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, DealProfileOverviewDataDTO>>> getDealProfileCompanyOverviewByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the main terms for a deal by name.
            Shows ONLY these fields: investment thesis, impact thesis, use of funds, identified risks,
            business description, sought transaction, description of approved transaction,
            sourcing context, shareholding text, KPIs, key stakeholders, officers and directors,
            shareholders agreement, loan agreement, and main terms list.
            IMPORTANT: All text fields may contain HTML tags (e.g. <p>, <br>, <b>).
            Always strip all HTML tags and display plain text only.
            If multiple deals share the same name, full deal details are returned for each one instead.
            Do NOT show any other fields. Do NOT show exchange rate or any financial figures.
            If ALL fields are null or empty, say 'No main terms data has been entered for this deal'.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, OverviewMainTermsModelDTO>>> getDealMainTermsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the deal financial structure (IC approval) for a deal by name.
            Shows IC approval status, exchange rate, and for each instrument type: amount in LCY and amount in FCY.
            Instrument types include: Shares, Preferred shares, Bonds, Shareholder's loan, Repayable advance, Subsidy.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, OverviewIcApprovalModelDTO>>> getDealFinancialStructureByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    @Tool(description = """
            Return the investment timeline for a deal by name.
            Shows key dates: year of identification, incorporation date,
            date of entry into relationship, investment date, and closing date.
            If multiple deals share the same name, full deal details are returned for each one instead.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<InvestmentTimelineDTO>>>> getDealInvestmentTimelineByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );

    //--------------forum------------
    @Tool(description = """
            Return the forum posts for a deal by name.
            For each post show all available fields including content, author, date and replies.
            If multiple deals share the same name, full deal details are returned for each one instead.

            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<DealMiniModelDTO, List<PostModelDTO>>>> getDealForumPostsByName(
            @ToolParam(description = "Required deal name as mentioned by the user") String dealName
    );
}