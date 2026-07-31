package com.africinvest.erp.controller.calendar;

import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.service.ExternalEvent.IExternalEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/erp/calendars/teams")
@RequiredArgsConstructor
public class TeamsCalendarController {

  @Qualifier("teamsCalendarImpl")
  private final IExternalEventService calendarService;

  /**** listing calendars*****/
  @GetMapping()
  public ResponseEntity<List<CommonCalendar>> getCalendars() throws IOException, GeneralSecurityException {
    try {
      return new ResponseEntity<>(calendarService.listCalendars(),HttpStatus.OK);
    } catch (IOException e) {
      return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }
}