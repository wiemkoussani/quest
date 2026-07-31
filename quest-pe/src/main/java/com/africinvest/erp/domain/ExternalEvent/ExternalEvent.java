package com.africinvest.erp.domain.ExternalEvent;

import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.listeners.ExternalEventListener;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@EntityListeners(ExternalEventListener.class)
public class ExternalEvent {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String thirdPartyId;

  @Column(nullable = false)
  @Enumerated(EnumType.STRING)
  private EventAPIProvider eventAPIProvider;

  @Column
  private String calendarId;

  @Column
  private String subject;

  @Column
  private String location;

  @Column
  private String startDateTime;

  @Column
  private String endDateTime;

  @Column
  private String onlineMeetingURL;

  @Column
  @ElementCollection
  private List<String> eventAttendees;

  @Column
  private Long externalCalendarId;


  public ExternalEvent() {
    eventAttendees = new ArrayList<>();
  }

  @Deprecated
  public ExternalEventDto toExternalEventEntityDto() {
    ExternalEventDto dto = new ExternalEventDto();

    if (this.getId() != null) {
      dto.setId(this.getId());
    }
    if (this.getEventAPIProvider() != null) {
      dto.setEventAPIProvider(this.getEventAPIProvider());
    }
    if (this.getThirdPartyId() != null) {
      dto.setThirdPartyId(this.getThirdPartyId());
    }
    if (this.getSubject() != null) {
      dto.setSubject(this.getSubject());
    }
    if (this.getLocation() != null) {
      dto.setLocation(this.getLocation());
    }
    if (this.getStartDateTime() != null) {
      dto.setStartDateTime(this.getStartDateTime());
    }
    if (this.getEndDateTime() != null) {
      dto.setEndDateTime(this.getEndDateTime());
    }
    if (this.getEventAttendees() != null && this.getEventAttendees().size() > 0) {
      dto.setEventAttendees(this.getEventAttendees());
    }
    if (this.getOnlineMeetingURL() != null) {
      dto.setOnlineMeetingURL(this.getOnlineMeetingURL());
    }
    if (this.getCalendarId() != null) {
      dto.setCalendarId(this.getCalendarId());
    }

    return dto;

  }


}
