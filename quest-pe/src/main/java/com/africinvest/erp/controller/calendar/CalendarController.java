package com.africinvest.erp.controller.calendar;

import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.service.calendar.ICalendarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/calendars")
public class CalendarController {

  private final ICalendarService calendarService;

  @GetMapping()
  public ResponseEntity<List<EventCalendarDto>> getEventsBetweenDates(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate) {
    return new ResponseEntity<>(
        calendarService.getEventsBetweenDates(
            new Date(Long.parseLong(startDate)), new Date(Long.parseLong(endDate))),
        HttpStatus.CREATED);
  }
}
