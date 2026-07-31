package com.africinvest.erp.controller.calendar;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.service.ExternalEvent.IExternalEventService;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/calendars/google")
@RequiredArgsConstructor
public class GoogleCalendarController {

  private final SessionBean sessionBean;

  @Value("${application.rootApplicationUrl:#{null}}")
  private String clientUrl;

  @Qualifier("googleCalendarImpl")
  private final IExternalEventService calendarService;


  /**** listing calendars*****/
  @GetMapping()
  public List<CommonCalendar> getCalendars() throws IOException, GeneralSecurityException {
    return calendarService.listCalendars();
  }

  @GetMapping("/url")
  public Map<String, String> getCalendarsUrl() throws IOException, GeneralSecurityException {
    Map<String, String> map = new HashMap<>();
    map.put("clientUrl", sessionBean.getBaseUrl().concat("v2/erp/api-configuration/calendar"));
    map.put("refreshUrl", sessionBean.getBaseUrl().concat("v2/erp/api-configuration/authorize/google"));
    map.put("driveUrl", sessionBean.getBaseUrl().concat("v2/erp/api-drive/authorize/google/drive"));
    map.put("clientContactUrl", sessionBean.getBaseUrl().concat("v2/erp/api-configuration/contact"));
    return map;
  }
}