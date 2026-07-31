package com.africinvest.erp.dto.ExternalEvent;

import com.africinvest.erp.domain.ExternalEvent.ExternalEvent;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExternalEventDto {

  protected Long id;
  protected EventAPIProvider eventAPIProvider;
  protected String thirdPartyId;
  protected String calendarId;
  protected String subject;
  protected String location;
  protected String startDateTime;
  protected String endDateTime;
  protected String onlineMeetingURL;
  protected List<String> eventAttendees;
  protected ThirdPartyConfigurationDto thirdPartyConfiguration;
  protected Long externalCalendarId;

  public ExternalEventDto() {
    eventAttendees = new ArrayList<>();
  }

  public ExternalEventDto(String startDateTime, String endDateTime, ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    eventAttendees = new ArrayList<>();
    this.startDateTime = startDateTime;
    this.endDateTime = endDateTime;
    this.thirdPartyConfiguration = thirdPartyConfigurationDto;
  }

  @Deprecated
  public ExternalEvent toExternalEventEntity() {
    ExternalEvent entity = new ExternalEvent();

    if (this.getId() != null) {
      entity.setId(this.getId());
    }
    if (this.getEventAPIProvider() != null) {
      entity.setEventAPIProvider(this.getEventAPIProvider());
    }
    if (this.getThirdPartyId() != null) {
      entity.setThirdPartyId(this.getThirdPartyId());
    }
    if (this.getSubject() != null) {
      entity.setSubject(this.getSubject());
    }
    if (this.getLocation() != null) {
      entity.setLocation(this.getLocation());
    }
    if (this.getStartDateTime() != null) {
      entity.setStartDateTime(this.getStartDateTime());
    }
    if (this.getEndDateTime() != null) {
      entity.setEndDateTime(this.getEndDateTime());
    }
    if (this.getEventAttendees().size() > 0) {
      entity.setEventAttendees(this.getEventAttendees());
    }
    if (this.getOnlineMeetingURL() != null) {
      entity.setOnlineMeetingURL(this.getOnlineMeetingURL());
    }
    if (this.getCalendarId() != null) {
      entity.setCalendarId(this.getCalendarId());
    }

    return entity;
  }


}
