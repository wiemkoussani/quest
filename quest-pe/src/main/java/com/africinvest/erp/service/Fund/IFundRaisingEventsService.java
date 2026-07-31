package com.africinvest.erp.service.Fund;

import com.africinvest.erp.agentic.model.event.EventModelDTO;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.fund.Event;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.fundRaising.EventDto;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import java.util.Date;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

public interface IFundRaisingEventsService {

  public ResultListWrapper<EventDto> getFundRaisingEventPage(PageRequest pageRequest,
      String displayEventParam,
      Long fundId,
      SpecificationConfig specificationConfig);

  List<EventModelDTO> getFundRaisingEventForModel(@NotNull Long fundId, @NotNull String displayEventParam);

  public List<EventDto> getFundRaisingEvents(
      String displayEventParam, SpecificationConfig specificationConfig);

  public EventDto saveEvent(EventDto event);

  public ResultListWrapper<EventDto> getEvents(int pageNumber, int itemPerPage);

  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate);

  public void deleteEvent(Long id);

  @Transactional
  EventDto getEvent(Long eventId, Integer revisionNumber) throws FundRaisingNotFoundException;

  /**
   * Get all events for a specific fund by its name.
   * Searches for funds matching the name and returns all associated events.
   */
  public List<EventDto> getEventsByFundName(String fundName);

  /**
   * Get events for a fund by name with date filtering.
   * Supports three modes:
   * - "upcoming": Events with startDate >= now
   * - "past": Events with endDate <= now
   * - "between": Events between startDate and endDate
   * - "all": All events for the fund
   */
  public List<EventCalendarDto> getEventsByFundNameWithDateFilter(
      String fundName, String filterType, Date startDate, Date endDate);

}
