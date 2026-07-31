package com.africinvest.erp.agentic.tool.generalTool;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.userManagement.AIUserModelDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IGeneralTool {
    @Tool(description = "Returns the current date and time converted to the user's timezone.")
    String getCurrentDateTime();

    @Tool(description = "Use the current user's account info to answer questions about their account.")
    AIUserModelDTO getAccountDetails();

    @Tool(description = "Returns a description of the chatbot, including its purpose and the modules it can answer questions about.")
    String getChatbotDescription();

    /**
     * Returns a brief description of the application.
     * Suitable for providing AI agents with context about the system.
     */
    @Tool(description = "Returns a description of the Quest application.")
    String getQuestApplicationDescription();

    @Tool(description = """
    Returns calendar events for the current user between two dates.
    ALWAYS call getCurrentDateTime() first. The returned value is the ONLY source of truth for dates.

    How to compute dates from getCurrentDateTime() result:
    - "today"      → startDate = date part of getCurrentDateTime(), endDate = same date
    - "tomorrow"   → startDate = date part of getCurrentDateTime() + 1 day, endDate = same as startDate
    - "this week"  → startDate MUST be the Monday of the week containing the date from getCurrentDateTime(), endDate MUST be the Sunday of the same week.
    - "next week"  → startDate MUST be the Monday of the week after the Sunday of this week, endDate MUST be the Sunday of that week.
    - A week ALWAYS starts on MONDAY and ends on SUNDAY regardless of what day today is.
    - NEVER start this week from today. NEVER add 7 days to today to get next week.
    - Example: if getCurrentDateTime() returns Wednesday 2026-04-22, then:
              - this week = Monday 2026-04-20 to Sunday 2026-04-26
              - next week = Monday 2026-04-27 to Sunday 2026-05-03
    - "this month" → startDate = 1st day of the month in getCurrentDateTime(), endDate = last day of same month
    - "next month" → startDate = 1st day of the month after getCurrentDateTime(), endDate = last day of that month
    - "upcoming"   → startDate = date part of getCurrentDateTime(), endDate = last day of same month

    CRITICAL:
    - NEVER use a hardcoded date. NEVER guess the date from your training data.
    - ALWAYS extract the date from the value returned by getCurrentDateTime().
    - If getCurrentDateTime() returns "2026-04-22 07:53:47 UTC", then today is 2026-04-22.
    - startDate and endDate MUST be in YYYY-MM-DD format.
    - startDate and endDate MUST belong to the year returned by getCurrentDateTime().
    """)
    ExplainableModelResponse<List<EventCalendarDto>> getCalendarEvents(
            @ToolParam(description = "Start date in YYYY-MM-DD format. MUST be derived from the value returned by getCurrentDateTime(), never guessed.")
            String startDate,
            @ToolParam(description = "End date in YYYY-MM-DD format. MUST be derived from the value returned by getCurrentDateTime(), never guessed.")
            String endDate
    );
}