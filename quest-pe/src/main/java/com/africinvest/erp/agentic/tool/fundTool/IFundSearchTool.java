package com.africinvest.erp.agentic.tool.fundTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.fund.FundMiniModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IFundSearchTool {

    /**
     * Get list of funds accessible to the current user.
     * Only returns funds the user has permission to access.
     */
    @Tool(description = "Get list of available funds that you have access to")
    List<String> getFundNames();

    @Tool(description = "Get list of available fund types")
    List<String> getAvailableFundTypes();

    @Tool(description = "Get list of available fund statuses")
    List<String> getAvailableFundStatuses();

    @Tool(description = "Get list of available currencies")
    List<String> getAvailableFundCurrencies();

    /**
     * Get all available countries where funds invest.
     * Returns a list of all countries that are currently associated with funds.
     */
    @Tool(description = "Get all available countries where accessible funds invest. Use this to see what regions exist in the system")
    List<String> getAvailableCountries();

    /**
     * Filter funds based on multiple criteria (status, type, currency, region, dates, and amount).
     * Returns only funds that match ALL provided criteria and that the user has access to.
     * Omit or pass null for any parameter you do not want to filter on.
     */
    @Tool(description = "Filter funds by any combination of: status, type, currency, region. Pass only the criteria you want to filter on; omit the rest.")
    ExplainableModelResponse<List<FundMiniModelDTO>> filterFunds(
            @ToolParam(description = "Fund names to filter",required = false) List<String> fundNames,
            @ToolParam(description = "Fund statuses to filter by, e.g. [\"Investing\", \"Fundraising\", \"Closed\"]", required = false) List<String> fundStatuses,
            @ToolParam(description = "Fund types to filter by, e.g. [\"Growth Fund\", \"Debt Fund\", \"Equity Fund\"]", required = false) List<String> fundTypes,
            @ToolParam(description = "Currency codes to filter by, e.g. [\"USD\", \"EUR\", \"GBP\"]", required = false) List<String> currencies,
            @ToolParam(description = "Country names to filter by, e.g. [\"Tunisia\", \"France\"]", required = false) List<String> countries);

    List<String> resolveFundNames(ExplainableModelResponse<?> response, List<String> names);
}
