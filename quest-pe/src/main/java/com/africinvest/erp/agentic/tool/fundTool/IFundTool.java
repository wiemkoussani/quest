package com.africinvest.erp.agentic.tool.fundTool;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.event.EventModelDTO;
import com.africinvest.erp.agentic.model.fund.*;
import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.investor.InvestorCashflowScheduleItem;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import com.africinvest.erp.dto.loan.LoanDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingInvestorVehicleDto;
import com.africinvest.erp.dto.financial.FinancialPositionStatementDto;
import com.africinvest.erp.dto.financial.ComprehensiveIncomeStatementDto;
import com.africinvest.erp.dto.financial.ChangesInNetAssetsStatementDto;
import com.africinvest.erp.dto.financial.CashflowsStatementDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.forum.PostDto;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.notice.DrawdownShortcutDto;
import jakarta.validation.constraints.NotNull;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import java.util.List;

/**
 * Interface for Fund Tool operations.
 * Applies the Dependency Inversion Principle by defining a contract for fund-related operations.
 */
public interface IFundTool {


    /**
     * Get detailed information about a fund by its name.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Tool(description = "Get detailed info about a fund by its name")
    ExplainableModelResponse<List<FundDetailsModelDTO>> getFundDetails(@ToolParam(description = "Fund name", required = true) String fundName);

    /**
     * Get fund portfolio and performance metrics by fund name.
     * Returns null if fund not found or user doesn't have access.
     */
    @Tool(description = "Get fund portfolio and performance metrics by fund name")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, FundCompaniesMetricsDto>>> getFundMetrics(@ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Count total number of funds accessible to the current user.
     */
    @Tool(description = "Count total number of accessible funds")
    long countTotalFunds();

//    /**
//     * Compare two funds in detail - metrics, parameters, and overall performance.
//     * Returns a comprehensive comparison including details, metrics, and global analysis.
//     * Access rights are enforced - returns null if user doesn't have access to either fund.
//     */
//    @Tool(description = "Compare two funds in detail including metrics, parameters, and global performance analysis. Shows detailed differences and similarities between the funds.")
//    FundComparisonModelDTO compareFunds(
//            @ToolParam(description = "Name of the first fund to compare (use getFundNames to get available names)") String fundName1,
//            @ToolParam(description = "Name of the second fund to compare (use getFundNames to get available names)") String fundName2);

    /**
     * Get fund profile information including basic fund details.
     * Returns information about currency, region, fund type, inception date, fund owner,
     * legal information, team contacts, and bank account details.
     */
    // summary fund size, allocation ,fund shareholders, performance overtime
    @Tool(description = "Retrieve the general profile and identification details of a fund, including fund name, short name, fund type, status, currency, regions, jurisdiction, address, inception date, ownership information, legal structure, incorporation details, management companies, placement agents, auditors, administrators, legal counsel, bank beneficiary name, and total commitments. The response provides a consolidated overview of the fund’s identity, governance, legal setup, and operational information.")
    ExplainableModelResponse<List<FundProfileModelDTO>> getFundProfileInfo(
            @ToolParam(description = "Fund name") String fundName);
    /**
     * Get fund main terms including commitment periods, fund duration, and investment range.
     */
    @Tool(description = "Retrieve the main terms and strategic information of a fund, including key persons, AC/IC composition, investment range, target company profile, risk management approach, co-investment and cross-investment policies, follow-on fund strategy, fund expenses, and operational observations. The response also includes key fund identification details such as fund name, status, type, and currency to help distinguish between funds with similar names")
    ExplainableModelResponse<List<FundMainTermsModelDTO>> getFundMainTerms(
            @ToolParam(description = "Fund name") String fundName);

    /**
     * Get fund fees information including management fees, expense caps, and financial arrangements.
     */
    @Tool(description = "Retrieve detailed fund fee structure information, including management fees during investing and divesting periods, caps on fund and organisational expenses, broken deal fees, hurdle rate, LP/GP profit split, carried interest arrangement, and share value per unit. The response also includes key fund identification details such as fund name, status, type, and currency to disambiguate between funds with similar names.")
    ExplainableModelResponse<List<FundFeesModelDTO>> getFundFeesInfo(
            @ToolParam(description = "Fund name") String fundName);

    /**
     * Get all important dates related to a fund including inception, closing dates, commitment periods, follow-on periods, fund term, subscription milestones, incorporation date, and pre-liquidation opening date, along with their descriptive fields when available.
     */
    @Tool(description = "Retrieve all key lifecycle dates of a fund, including inception date, incorporation date, first and last closing dates, commitment period dates, follow-on period dates, fund term date, last subscription date, and pre-liquidation opening date. The response also includes key fund identification details such as fund name, status, type, and currency to disambiguate between funds with similar names.")
    ExplainableModelResponse<List<FundDatesModelDTO>> getFundDatesInfo(
            @ToolParam(description = "Fund name") String fundName);
    /**
     * Get information about overlapping funds and follow-on funds.
     */
    @Tool(description = "Get information about overlapping funds(name, description). The response also includes key fund identification details such as fund name, status, type, and currency to disambiguate between funds with similar names.")
    ExplainableModelResponse<List<FundOverlapModelDTO>> getFundOverlapInfo(
            @ToolParam(description = "Fund name ") String fundName);

    /**
     * Get fund fiscal data.
     */
    @Tool(description = "Get fund fiscal data")
    ExplainableModelResponse<List<FundFiscalDataModelDTO>> getFundFiscalData(
            @ToolParam(description = "Fund name ") String fundName);

    /**
     * Get all valuations for a fund by its name.
     * Returns a list of all valuation histories with complete details for the specified fund.
     * Valuations are sorted by calculation date from oldest to newest.
     * Returns empty list if fund not found, has no valuations, or user doesn't have access.
     */
    @Tool(description = "Get all valuations for a fund by its name. Returns complete valuation details including dates, financial metrics, and performance indicators")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ValuationHistoryDto>>>> getValuationsByFundName(
            @ToolParam(description = "Fund name") String fundName);

    @Tool(description = "Get all fundraising opportunities for a fund by its name. Shows investor details, status, leads, contacts, and amount information for each opportunity")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<FundRaisingModelDTO>>>> getFundRaisingByFundName(@ToolParam(description = "Fund name")String fundName);

    /**
     * Get all events for a specific fund by its name.
     * Returns a list of all events associated with the fund including event name, type, dates,
     * locations, target investors, users, and documents.
     * Events are sorted with the most recent first.
     * Returns empty list if fund not found, has no events, or user doesn't have access.
     */
    @Tool(description = "Get all events associated with a fund identified by its name. The response includes event details such as event type, subject, start and end dates, locations, internal participants, target investors, and related funds. Results can be filtered by time (all, upcoming, previous).")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<EventModelDTO>>>> getFundEvents(
            @NotNull @ToolParam(description = "Fund name used to identify the fund") String fundName,
            @NotNull @ToolParam(description = "Event time filter: all (default) | upcoming | previous") String eventTimeFilter
    );

    /**
     * Get events for a fund by name with date filtering.
     * Supports filtering by: "upcoming" (future events), "past" (historical events), 
     * "between" (specify start and end dates), or "all" (all events).
     */
    @Tool(description = "Get events for a fund with date filtering: upcoming (future events), past (historical events), between (specify dates), or all. Returns calendar event details with dates and titles.")
    List<EventCalendarDto> getFundEventsByDateFilter(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Filter type: 'upcoming', 'past', 'between', or 'all'") String filterType,
            @ToolParam(description = "Start date for 'between' filter (milliseconds since epoch), or null for other filters") Long startDateMillis,
            @ToolParam(description = "End date for 'between' filter (milliseconds since epoch), or null for other filters") Long endDateMillis);

    /**
     * Get all fundraising activities for a specific fund.
     * Returns a list of all fundraising activities with complete details including subject, type,
     * introducer, introduced date, internal and external participants, related investors and entities,
     * documents, and notes.
     * Returns empty list if fund not found, has no fundraising activities, or user doesn't have access.
     */
    @Tool(description = "Retrieve all activities for a fund. Shows details including activity subject, type, internal and external participants, involved investors, introducer information, activity dates, and associated documents.")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ActivityModelDTO>>>> getFundActivities(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    List<ActivityDto> getFundRaisingActivities(String fundName);

    /**
     * Get the statement of financial position for a fund by its name.
     * Returns the latest financial position statement including assets, liabilities, and net assets.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Tool(description = "Get the statement of financial position for a fund by its name. Shows financial assets, liabilities, cash, capital, and net assets information.")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<FinancialPositionStatementDto>>>> getFinancialPositionStatement(
            @ToolParam(description = "Fund name") String fundName);

    /**
     * Get the statement of comprehensive income for a fund by its name.
     * Returns the latest comprehensive income statement including income sources and operating expenses.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Tool(description = "Get the statement of comprehensive income for a fund by its name. Shows income sources (interest, dividends, gains) and operating expenses (management, administration, custody fees).")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ComprehensiveIncomeStatementDto>>>> getComprehensiveIncomeStatement(
            @ToolParam(description = "Fund name") String fundName);

    /**
     * Get the statement of changes in net assets for a fund by its name.
     * Returns the latest statement of changes in net assets including asset attributions, redemptions,
     * transactions, and gains/losses for the period.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Tool(description = "Get the statement of changes in net assets for a fund by its name. Shows net assets attributable to holders and partners, share transactions, gains or losses, and net changes during the period.")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<ChangesInNetAssetsStatementDto>>>> getChangesInNetAssetsStatement(
            @ToolParam(description = "Fund name") String fundName);

    /**
     * Get the statement of cashflow for a fund by its name.
     * Returns the latest statement of cashflow including operating activities, financing activities,
     * and cash movements during the period.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Tool(description = "Get the statement of cashflow for a fund by its name. Shows cash flows from operating activities, financing activities, cash movements, interest, dividends, and other cash-related information.")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<CashflowsStatementDto>>>> getFundCashflowStatement(
            @ToolParam(description = "Fund name") String fundName);

    /**
     * Get the dynamic fund team by fund name.
     * Returns team member details and composition for the specified fund.
     * Access rights are automatically enforced - returns null if user doesn't have access.
     */
    @Tool(description = "Get the dynamic fund team by fund name. Shows team member details and team composition for the fund.")
    DynamicFundTeamDto getFundTeamByName(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Get list of documents for a fund by its name.
     * Returns a table with document details including name, description, categories, year, and related information.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    List<DocumentDto> getFundDocuments(
            String fundName);

    @Tool(description = "Get list of documents for a fund by its name. Returns a table with document details including name, description, categories, year, and related entities")
    ExplainableModelResponse<List<EntityResponseModelDTO<FundMiniModelDTO, List<DocumentModelDTO>>>> getFundDocument(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Display forum posts for a fund by its name.
     * Returns all forum posts associated with the fund.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Display all forum posts for a fund by its name. Shows posts with titles, content, authors, creation dates, and comments.")
    List<PostDto> displayFundForumPosts(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Display all relations for a given fund by its name.
     * Returns all entities (contacts, companies, deals, etc.) linked to the fund.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Display all relations for a fund by its name. Shows all linked entities including contacts, companies, deals, and other funds with their link types, subtypes, and descriptions.")
    List<DynamicRelationDto> displayFundRelations(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Display all follow-ups for a fund by its name.
     * Returns all follow-up items associated with the fund.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Display all follow-ups for a fund by its name. Shows follow-up items with details including names, descriptions, due dates, status, and responsible persons.")
    List<FollowUpDto> displayFundFollowUps(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Get all alerts for a specific fund by its name.
     * Returns a list of alerts paginated and filtered for the given fund.
     * Only returns alerts the user has permission to access.
     */
    @Tool(description = "Get alerts for a fund by its name. Returns all alerts associated with the specified fund.")
    List<AlertDto> getFundAlerts(
            @ToolParam(description = "Fund name to retrieve alerts for") String fundName);

    /**
     * Get upcoming alerts for a specific fund by its name.
     * Returns upcoming alerts sorted in ascending order.
     */
    @Tool(description = "Get upcoming alerts for a fund by its name")
    List<AlertDto> getFundUpcomingAlerts(
            @ToolParam(description = "Fund name to retrieve upcoming alerts for") String fundName);

    /**
     * Get past alerts for a specific fund by its name.
     * Returns past alerts sorted in descending order.
     */
    @Tool(description = "Get past alerts for a fund by its name")
    List<AlertDto> getFundPastAlerts(
            @ToolParam(description = "Fund name to retrieve past alerts for") String fundName);

    /**
     * Get investor notices for a specific fund by its name.
     * Returns all notices associated with the fund including subject, issue date, due date, and purpose.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Get investor notices for a fund by its name. Shows all notices with details including subject, issue date, due date, and purpose.")
    List<com.africinvest.erp.dto.notice.NoticeShortcutDto> getFundNotices(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Get fund drawdowns and distributions by fund name.
     * Returns all drawdowns and distributions with details including date, amount, type, and status.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Get fund drawdowns and distributions by fund name. Shows all drawdowns/distributions with dates, amounts, types, and status information.")
    ResultListWrapper<DrawdownShortcutDto> getFundDrawdownsDistributions(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Get all investors for a specific fund by its name.
     * Returns a list of all investors/shareholders in the fund including their commitment amounts,
     * commitment portions, closing dates, and shareholding statistics.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Get all investors for a fund by its name. Shows investor details including investment commitment amounts, commitment portions, shareholding type, closing dates, and investment statistics.")
    List<FundShareholdingInvestorVehicleDto> getFundInvestors(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Get capital calls and distributions for a specific fund by its name.
     * Returns paginated capital calls and distributions with details including dates, amounts, types, and status.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Get capital calls and distributions for a fund by its name. Shows all capital calls and distribution details including date, amount, type, and status information.")
    ResultListWrapper<CapitalCallAndDistDto> getFundCapitalCallsAndDistributions(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Get all releases (sub-funds) for a specific fund by its name.
     * Returns paginated list of all sub-funds with complete details including fund names, currencies, statuses, and performance metrics.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Get all releases (sub-funds) for a fund by its name. Shows sub-fund details including names, currencies, statuses, creation dates, and performance information.")
    ResultListWrapper<com.africinvest.erp.dto.fund.SubFundDto> getFundReleases(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Display the portfolio of a fund by its name.
     * Returns a paginated list of all deals in the fund's portfolio with performance metrics.
     * Access rights are automatically enforced - returns empty list if user doesn't have access.
     */
    @Tool(description = "Display the portfolio of a fund by its name. Shows all deals in the portfolio with performance metrics and valuation details.")
    ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> getFundPortfolio(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);

    /**
     * Get all loans for a fund by its name with pagination and filtering.
     * Returns a paginated list of loans associated with the specified fund.
     * Access rights are enforced - returns empty result if user doesn't have access to the fund.
     */
    @Tool(description = "Get all loans for a fund by its name with pagination, sorting, and filtering options")
    ResultListWrapper<LoanDto> getFundLoans(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Page number (default: 1)", required = false) Integer page,
            @ToolParam(description = "Items per page (default: 20)", required = false) Integer itemsPerPage,
            @ToolParam(description = "Sort field (default: id)", required = false) String sortField,
            @ToolParam(description = "Sort order - ASC or DESC (default: DESC)", required = false) String order);

    /**
     * Get fund transactions (cashflows) by fund name with pagination and filtering.
     * Returns a paginated list of fund transactions including investments, distributions, and other movements.
     * Access rights are enforced - returns empty result if user doesn't have access to the fund.
     */
    @Tool(description = "Get fund transactions by fund name. Shows all transactions (cashflows) for a fund including investments, distributions, and other movements sorted by date.")
    ResultListWrapper<FundCashflowLiteDto> getFundTransactions(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Page number (default: 1)", required = false) Integer page,
            @ToolParam(description = "Items per page (default: 20)", required = false) Integer itemsPerPage,
            @ToolParam(description = "Sort field (default: date)", required = false) String sortField,
            @ToolParam(description = "Sort order - ASC or DESC (default: DESC)", required = false) String order);

    /**
     * Get investor cashflow schedule for a fund by its name.
     * Returns cashflow schedule items showing projected or simulated cash flows for investors.
     * Optional parameters: investorName for filtering by specific investor, and fromDate/toDate for date range filtering.
     * Access rights are enforced - returns empty result if user doesn't have access to the fund.
     */
    @Tool(description = "Get investor cashflow schedule for a fund by its name. Shows projected or simulated cash flows including contributions, distributions, and net cash flows for investors in the fund.")
    ResultListWrapper<InvestorCashflowScheduleItem> getFundCashflowSchedule(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Optional: specific investor name to filter by (e.g., investor entity name)") String investorName,
            @ToolParam(description = "Optional: start date for cashflow schedule in milliseconds since epoch") Long fromDate,
            @ToolParam(description = "Optional: end date for cashflow schedule in milliseconds since epoch") Long toDate);

    /**
     * Get management fees for a fund by its name with filtering by years.
     * Returns a paginated list of management fees data including investor information, commitment details,
     * and fees broken down by year.
     * Access rights are enforced - returns empty result if user doesn't have access to the fund.
     */
    @Tool(description = "Get management fees for a fund by its name. Shows management fees by investor including commitment percentage, total commitment, and fees breakdown by year.")
    ResultListWrapper<ManagementFeesDto> getFundManagementFees(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName,
            @ToolParam(description = "Optional: filtered years to include in results, e.g. [2023, 2024]", required = false) List<Integer> filteredYears,
            @ToolParam(description = "Page number (default: 1)", required = false) Integer page,
            @ToolParam(description = "Items per page (default: 20)", required = false) Integer itemsPerPage);

    /**
     * Get receivables for a fund by its name.
     * Returns receivables with pagination and filtering options.
     * Access rights are automatically enforced.
     */
    @Tool(description = "Get receivables for a fund by its name")
    ResultListWrapper<ReceivableDto> getFundReceivables(
            @ToolParam(description = "Fund name (use getFundNames to get available names)") String fundName);
}