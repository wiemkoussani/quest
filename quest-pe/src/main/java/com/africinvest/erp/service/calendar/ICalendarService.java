package com.africinvest.erp.service.calendar;

import com.africinvest.erp.dto.fundRaising.EventCalendarDto;

import java.util.Date;
import java.util.List;

public interface ICalendarService {

  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate);

}
