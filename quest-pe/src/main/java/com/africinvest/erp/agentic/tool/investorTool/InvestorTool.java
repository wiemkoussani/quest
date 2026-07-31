package com.africinvest.erp.agentic.tool.investorTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.followUp.FollowUpModelDTO;
import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.agentic.model.investor.*;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface InvestorTool {

    @Tool(description = """
    Returns the full profile of a specific investor.
    Trigger: user asks about identity, background or profile-level data of an investor.
    Covers: name, status, category, type, AUM, establishment date, website,
    target countries, placement agents, owners, address and investment interests.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<InvestorMainModelDTO>> getInvestorMain(
            @ToolParam(description = "Exact investor name as returned by resolveInvestorNames")
            String exactInvestorName);

    @Tool(description = """
    Returns financial performance metrics and portfolio overview for a specific investor.
    Trigger: user asks about financial performance, portfolio exposure or investment metrics.
    Covers: committed capital, paid-in, distributed, FMV, total invested, realized proceeds,
    gross multiple, capital gain, exit multiples, number of portfolio companies, cut-off date.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorOverviewModelDTO>>>getInvestorOverview(
            @ToolParam(description = "Exact investor name as returned by resolveInvestorNames")
            String exactInvestorName);

    @Tool(description = """
    Returns the full KYC and compliance profile for a specific investor.
    Trigger: user asks about compliance, due diligence or regulatory data.
    Covers: FATCA status, CRS status, KYC risk level, beneficial owners, KYC comments,
    available risk reference types and full KYC audit/revision history.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, InvestorKycModelDTO>>> getInvestorKyc(
            @ToolParam(description = "Exact investor name as returned by resolveInvestorNames")
            String exactInvestorName);

    @Tool(description = """
    Returns all documents attached to a specific investor.
    Trigger: user asks to see, list or retrieve documents, files or attachments for an investor.
    Examples: 'show documents for Alpha', 'what files does CDC have', 'list attachments of AfricInvest'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<DocumentModelDTO>>>>   getInvestorDocuments(String investorName);

    @Tool(description = """
    Returns all alerts and reminders associated with a specific investor.
    Trigger: user asks about alerts, reminders, deadlines or scheduled notifications for an investor.
    Examples: 'show alerts for Alpha', 'any reminders for CDC', 'what are the upcoming alerts of AfricInvest'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<AlertModelDTO>>>>  getInvestorAlerts(String investorName);

    @Tool(description = """
    Returns fund shareholdings and financial exposure for a specific investor at a given valuation date.
    Trigger: user asks about fund positions, shareholdings, NAV, residual value or fund exposure.
    The date is a valuation date for computing financial stats — not a filter on records.
    If no date is mentioned by the user, pass null and today's date will be used automatically.
    Examples: 'show funds for Alpha', 'shareholdings of CDC as of 31/12/2022', 'fund exposure of AfricInvest end of 2023'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundShareholdingModelDTO>>>> getInvestorFundShareholdings(String investorName, String date);

    @Tool(description = """
    Returns all bank accounts registered for a specific investor.
    Trigger: user asks about banking details, IBAN, SWIFT codes or beneficiary information.
    Examples: 'show bank accounts for Alpha', 'what is the IBAN of CDC', 'banking details of AfricInvest'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<BankAccountModelDTO>>>> getInvestorBankAccounts(String investorName);



    @Tool(description = """
    Returns all investment vehicles associated with a specific investor.
    Trigger: user asks about vehicles, SPVs or legal structures linked to an investor.
    Examples: 'show vehicles for Alpha', 'list SPVs of CDC', 'what vehicles does AfricInvest have'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<InvestorVehicleModelDTO>>>> getInvestorVehicles(String investorName);

    @Tool(description = """
    Returns all fund raisings associated with a specific investor.
    Trigger: user asks about fund raisings, fundraising rounds or capital raising activity for an investor.
    Examples: 'show fund raisings for Alpha', 'fundraising history of CDC', 'what funds is AfricInvest raising'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FundRaisingModelDTO>>>> getFundRaisingsByInvestor(String investorName);

    @Tool(description = """
    Returns all fund contacts associated with a specific investor.
    Trigger: user asks about fund contacts, AC members, signatories, monitoring contacts,
    legal contacts, administration contacts, capital call contacts or proxy AC members for an investor.
    Examples: 'show fund contacts for Alpha', 'who are the AC members of CDC', 'signatories of AfricInvest'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<ContactInvestorModelDTO>>>> getInvestorFundContacts(String investorName);

    @Tool(description = """
    Returns all activities and meetings logged for a specific investor.
    Trigger: user asks about activities, meetings, calls, interactions or engagement history for an investor.
    Examples: 'show activities for Alpha', 'meetings with CDC', 'interaction history of AfricInvest'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<ActivityInvestorModelDTO>>>> getActivitiesByInvestor(String investorName);

    @Tool(description = """
    Returns all follow-ups linked to a specific investor.
    Trigger: user asks about follow-ups, pending actions, next steps or CRM follow-up history for an investor.
    Examples: 'show follow-ups for Alpha', 'any pending follow-ups for CDC', 'follow-up history of AfricInvest'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<FollowUpModelDTO>>>> getFollowUpsByInvestor(String investorName);

    @Tool(description = """
    Returns all relations and dynamic links associated with a specific investor.
    Trigger: user asks about relations, links, connected entities, fund governance
    or related entities for an investor.
    Examples: 'show relations for Alpha', 'what entities are linked to CDC',
    'fund governance links of AfricInvest'.
    Prerequisite: call resolveInvestorNames first to resolve the exact investor name.
    """)
    ExplainableModelResponse<List<EntityResponseModelDTO<InvestorMainModelDTO, List<DynamicRelationModelDTO>>>> getInvestorRelations(String investorName);
}