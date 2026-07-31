package com.africinvest.erp.agentic.tool.generalTool;

import com.africinvest.erp.agentic.model.routing.AgentRoute;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.agent.ResponseStatus;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.userManagement.AIUserModelDTO;
import com.africinvest.erp.service.UserManagement.AIUserService;
import com.africinvest.erp.service.calendar.ICalendarService;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Component
@Transactional(readOnly = true)
public class GeneralTool implements IGeneralTool {
    private final AIUserService aiUserService;
    private final ICalendarService calendarService ;

    public GeneralTool(AIUserService aiUserService , ICalendarService calendarService) {
        this.aiUserService = aiUserService;
        this.calendarService = calendarService;
    }

    @Override
    public String getCurrentDateTime() {
        ZoneId userZone = LocaleContextHolder.getTimeZone().toZoneId();
        ZonedDateTime userTime = Instant.now().atZone(userZone);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
        return userTime.format(formatter);
    }

    @Override
    public AIUserModelDTO getAccountDetails() {
        Principal principal = SecurityContextHolder.getContext().getAuthentication();
        return aiUserService.getUserModelByPrincipal(principal);
    }

    @Override
    public String getChatbotDescription() {
        return String.format("""
            Chatbot Name: QuestAssistant
            Description: an app awareness and multi-agent chatbot that answers questions about the following modules:
            %s
            Context:
            The chatbot operates within the Quest CRM and private equity management platform.
            """, AgentRoute.formatRoutes());
    }

    @Override
    public String getQuestApplicationDescription() {
        return """
            Quest is a CRM and private equity management platform.
            It helps manage deals, funds, companies, and contacts,
            and track investments, portfolio metrics, and client interactions.
            """;
    }

    @Override
    public ExplainableModelResponse<List<EventCalendarDto>> getCalendarEvents(String startDate, String endDate) {
        ZoneId zone = LocaleContextHolder.getTimeZone().toZoneId();
        LocalDate today = LocalDate.now(zone);

        LocalDate parsedStart = LocalDate.parse(startDate);
        LocalDate parsedEnd = LocalDate.parse(endDate);

        if (parsedStart.getYear() != today.getYear() || parsedEnd.getYear() != today.getYear()) {
            return new ExplainableModelResponse<>(
                    null,
                    String.format("Wrong dates detected. Today is %s. You passed startDate=%s and endDate=%s. Please recompute the correct dates and call again.", today, startDate, endDate),
                    ResponseStatus.ERROR,
                    "Recompute startDate and endDate using the current date and call getCalendarEvents again."
            );
        }

        Date start = Date.from(parsedStart.atStartOfDay(zone).toInstant());
        Date end   = Date.from(parsedEnd.atTime(23, 59, 59).atZone(zone).toInstant());

        List<EventCalendarDto> events = calendarService.getEventsBetweenDates(start, end);

        String verification = String.format(
                "Today is %s. You queried from %s to %s. " +
                        "Verify these dates match exactly what the user asked for. " +
                        "If they are wrong, call getCalendarEvents again with the corrected dates.",
                today, parsedStart, parsedEnd
        );

        if (events.isEmpty()) {
            return new ExplainableModelResponse<>(
                    events,
                    String.format("No events found between %s and %s. %s", parsedStart, parsedEnd, verification),
                    ResponseStatus.NO_RESULTS,
                    "If the dates are correct, inform the user there are no events. If the dates are wrong, call getCalendarEvents again with corrected dates."
            );
        }

        return new ExplainableModelResponse<>(
                events,
                String.format("Found %d event(s) between %s and %s. %s", events.size(), parsedStart, parsedEnd, verification),
                ResponseStatus.SUCCESS,
                "If the dates do not match what the user asked, call getCalendarEvents again with the corrected dates."
        );
    }
}
