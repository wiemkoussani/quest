package com.africinvest.erp.agentic.tool.portfolioTool;

import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.portfolio.*;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;
import java.util.Set;

public interface IPortfolioTool {

  @Tool(description = """
            Returns the list of portfolio deal names accessible to the current user.
            Use ONLY when the user explicitly asks to list, browse or count all portfolio deals.
            """)
  ExplainableModelResponse<List<String>> getPortfolioDealNames();

  @Tool(description = """
            Returns financial performance KPIs for a specific portfolio deal.
            Trigger: user asks about performance, returns, IRR, MoM, gain/loss, realized or unrealized metrics.
            Covers: REALIZED (cost, dividends, exit proceeds, gain/loss, MoM, IRR),
            UNREALIZED (cost, dividends, FMV, gain/loss, MoM, IRR),
            OVERALL (valuation method, gain/loss, MoM, IRR).
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioPerformanceMetricsDto>> getPortfolioPerformanceKPIs(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns investment transactions and cashflows for a specific portfolio deal.
            Trigger: user asks about transactions, cashflows, investments or disbursements.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioTransactionSlimDto>> getDealPortfolioTransactions(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns valuation cashflows for a specific portfolio deal.
            Trigger: user asks about valuations, FMV, or valuation history.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioTransactionSlimDto>> getDealPortfolioValuation(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns the full shareholding position for a specific portfolio deal.
            Trigger: user asks about position, shareholding, commitment, subscription, quantities or paid amounts.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<PortfolioPositionSlimDto> getDealPortfolioPosition(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns loan and debt facility details for a specific portfolio deal.
            Trigger: user asks about loans, debt, facilities, interest or loan duration.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioLoanSlimDto>> getDealPortfolioLoans(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns the deal team for a specific portfolio deal.
            Trigger: user asks about team members, roles, officers or who is responsible.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<TeamMemberModelDTO>> getDealPortfolioTeam(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns all process instances for a specific portfolio deal.
            Trigger: user asks about processes, workflows, steps or current state.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<ProcessInstanceSummaryModelDTO>> getDealPortfolioProcesses(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns all fees for a specific portfolio deal.
            Trigger: user asks about fees, advisor costs, budget or re-invoiced amounts.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<FeesModelDTO>> getDealPortfolioFees(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns all financial instruments for the company linked to a specific portfolio deal.
            Trigger: user asks about instruments, equity, shares, or financial structure.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<InstrumentModelDTO>> getDealPortfolioInstruments(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns committee meetings for a specific portfolio deal.
            Trigger: user asks about committee, IC meetings, board meetings or approval dates.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<CommitteeMeetingModelDTO>> getDealPortfolioCommittee(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns the ESG fiche for a specific portfolio deal.
            Trigger: user asks about ESG, environmental, social or governance assessment.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<FicheESGModelDTO> getDealPortfolioEsg(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns follow-ups for a specific portfolio deal.
            Trigger: user asks about follow-ups, pending actions or next steps.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<FollowUpSummaryModelDTO>> getDealPortfolioFollowUps(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns checklists for a specific portfolio deal.
            Trigger: user asks about checklists or compliance items.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<?>> getDealPortfolioChecklists(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns forum posts for a specific portfolio deal.
            Trigger: user asks about forum, posts, discussions or comments.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<?>> getDealPortfolioForum(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns value creation action plans for a specific portfolio deal.
            Trigger: user asks about value creation, action plans or ESG action plans.
            If user asks specifically for ESG action plans pass category='ESG', otherwise leave empty.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<?>> getDealPortfolioValueCreationPlan(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName,
          @ToolParam(description = "Optional: 'ESG' for ESG-only action plans, otherwise leave empty")
          String category);

  @Tool(description = """
            Returns receivables for a specific portfolio deal.
            Trigger: user asks about receivables, invoices, accounts receivable or payments due.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioReceivableSlimDto>> getDealPortfolioReceivables(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns reminders and alerts for a specific portfolio deal.
            Trigger: user asks about reminders, alerts or scheduled notifications.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioReminderSlimDto>> getDealPortfolioReminders(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns compliance alerts for a specific portfolio deal.
            Trigger: user asks about compliance alerts, rules or violations.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioComplianceAlertSlimDto>> getDealPortfolioComplianceAlerts(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns the company overview for a specific portfolio deal.
            Trigger: user asks about company profile, overview, development stage or company background.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<EntityResponseModelDTO<Deal, CompanyOverviewData>>  getDealPortfolioCompanyOverview(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns activities and meetings logged for a specific portfolio deal.
            Trigger: user asks about activities, meetings, calls or interaction history.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<ActivityDealModelDTO>> getDealPortfolioActivities(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns stakeholders for a specific portfolio deal.
            Trigger: user asks about stakeholders, deal sources, banks, consultants or board members.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<StakeholdersByRoleModelDTO>> getDealPortfolioStakeholders(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns related deals for a specific portfolio deal.
            Trigger: user asks about related deals, follow-on deals or other deals for the same company.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<DealPortfolioSummaryDto> getDealPortfolioRelatedDeals(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns governance committee members for a specific portfolio deal.
            Trigger: user asks about governance, board of directors, audit committee or remuneration committee.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<GovernanceViewModelDTO> getDealPortfolioGovernance(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns the shareholding structure for a specific portfolio deal.
            Trigger: user asks about shareholders, share capital, ownership structure or nominal value.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<EntityResponseModelDTO<Deal, ShareholdingModelDTO>> getDealPortfolioShareholding(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns co-investors for a specific portfolio deal.
            Trigger: user asks about co-investors, co-investment or other investors in the deal.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<Set<CoInvestorModelDTO>> getDealPortfolioCoInvestors(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns the phase status history for a specific portfolio deal.
            Trigger: user asks about history, phase transitions or workflow progression.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<EntityResponseModelDTO<Deal, PortfolioDealHistory>> getDealPortfolioHistory(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns documents for a specific portfolio deal.
            Trigger: user asks about documents, files or attachments.
            If user asks specifically for ESG documents pass documentType='ESG', otherwise leave empty.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<DocumentModelDTO>> getDealPortfolioDocuments(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName,
          @ToolParam(description = "Optional: 'ESG' for ESG-only documents, otherwise leave empty")
          String documentType);

  @Tool(description = """
            Returns affiliates and group legal structure for a specific portfolio deal.
            Trigger: user asks about affiliates, group structure, subsidiaries or ownership.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<PortfolioDealAffiliateSimpleDto>> getDealPortfolioAffiliates(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns actions and next steps for a specific portfolio deal.
            Trigger: user asks about actions, next steps or tasks.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<ActionModelDTO>> getDealPortfolioActions(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName);

  @Tool(description = """
            Returns deal metrics by category for a specific portfolio deal.
            Trigger: user asks about metrics, KPIs, financial data, impact data, operating metrics or risk.
            Categories: 'Financial', 'Impact Data', 'Operating Metrics', 'Risk'. Leave empty for all.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<EntityResponseModelDTO<DealDetailsModelDTO, String>>> getPortfolioDealMetrics(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName,
          @ToolParam(description = "Optional: 'Financial', 'Impact Data', 'Operating Metrics', 'Risk', or leave empty for all")
          String category);

  @Tool(description = """
            Returns the ESG impact data for a specific portfolio deal.
            Trigger: user asks about ESG impact, impact data or social/environmental impact.
            Prerequisite: call resolveDealNames first to resolve the exact deal name.
            """)
  ExplainableModelResponse<List<EntityResponseModelDTO<DealDetailsModelDTO, List<ImpactDataModelDTO>>>> getDealPortfolioImpactData(
          @ToolParam(description = "Exact deal name as returned by resolveDealNames")
          String dealName) ; }