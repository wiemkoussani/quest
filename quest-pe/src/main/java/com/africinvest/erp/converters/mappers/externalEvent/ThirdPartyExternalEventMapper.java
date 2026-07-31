package com.africinvest.erp.converters.mappers.externalEvent;

import com.africinvest.erp.apiClients.ZoomAPI.ZoomMeeting;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.thirdParty.ExternalCalendar;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.google.api.services.calendar.model.EventAttendee;
import com.google.api.services.calendar.model.EventDateTime;
import com.microsoft.graph.models.Attendee;
import org.mapstruct.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class})
public interface ThirdPartyExternalEventMapper {

  @IterableMapping(qualifiedByName = "googleEventToExternalEventDto")
  List<ExternalEventDto> googleEventListToExternalEventDtoList(List<com.google.api.services.calendar.model.Event> googleEvents, @Context String calendarId);

  @Named("googleEventToExternalEventDto")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "thirdPartyId", source = "id")
  @Mapping(target = "eventAPIProvider", expression = "java(setGoogleEventAPIProvider())")
  @Mapping(target = "subject", source = "summary")
  @Mapping(target = "startDateTime", source = "start", qualifiedByName = "getGoogleEventStartDateTime")
  @Mapping(target = "endDateTime", source = "end", qualifiedByName = "getGoogleEventEndDateTime")
  @Mapping(target = "onlineMeetingURL", source = "hangoutLink")
  @Mapping(target = "calendarId", expression = "java( calendarId )")
  @Mapping(target = "eventAttendees", source = "attendees", qualifiedByName = "getGoogleEventAttendees")
  ExternalEventDto googleEventToExternalEventDto(com.google.api.services.calendar.model.Event ev, @Context String calendarId);

  @Named("getGoogleEventStartDateTime")
  default String getGoogleEventStartDateTime(EventDateTime start) {
    if (start.getDate() != null) {
      return start.getDate().toString();
    } else if (start.getDateTime() != null) {
      return start.getDateTime().toString();
    } else {
      return null;
    }
  }

  @Named("getGoogleEventEndDateTime")
  default String getGoogleEventEndDateTime(EventDateTime end) {
    if (end.getDate() != null) {
      return end.getDate().toString();
    } else if (end.getDateTime() != null) {
      return end.getDateTime().toString();
    } else {
      return null;
    }
  }

  default EventAPIProvider setGoogleEventAPIProvider() {
    return EventAPIProvider.GOOGLE;
  }

  @Named("getGoogleEventAttendees")
  default List<String> getGoogleEventAttendees(List<EventAttendee> eventAttendees) {
    List<String> listOfAttendees = new ArrayList<>();
    if (eventAttendees != null) {
      for (EventAttendee attendee : eventAttendees) {
        listOfAttendees.add(attendee.getEmail());
      }
    }
    return listOfAttendees;
  }

  @IterableMapping(qualifiedByName = "microsoftEventToExternalEventDto")
  List<ExternalEventDto> microsoftEventListToExternalEventListDto(List<com.microsoft.graph.models.Event> microsoftEvents, @Context String calendarId);

  @Named("microsoftEventToExternalEventDto")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "thirdPartyId", source = "id")
  @Mapping(target = "eventAPIProvider", expression = "java(setMicrosoftEventAPIProvider())")
  @Mapping(target = "location", source = "location.displayName")
  @Mapping(target = "startDateTime", source = "start.dateTime")
  @Mapping(target = "endDateTime", source = "end.dateTime")
  @Mapping(target = "onlineMeetingURL", source = "onlineMeeting.joinUrl")
  @Mapping(target = "calendarId", expression = "java( calendarId )")
  @Mapping(target = "eventAttendees", source = "attendees", qualifiedByName = "getMicrosoftEventAttendees")
  ExternalEventDto microsoftEventToExternalEventDto(com.microsoft.graph.models.Event event, @Context String calendarId);

  default EventAPIProvider setMicrosoftEventAPIProvider() {
    return EventAPIProvider.MICROSOFT;
  }

  @Named("getMicrosoftEventAttendees")
  default List<String> getMicrosoftEventAttendees(List<Attendee> eventAttendees) {
    List<String> listOfAttendees = new ArrayList<>();
    if (eventAttendees != null) {
      for (Attendee attendee : eventAttendees) {
        if (attendee.emailAddress != null) {
          listOfAttendees.add(attendee.emailAddress.address);
        }
      }
    }
    return listOfAttendees;
  }

  @IterableMapping(qualifiedByName = "zoomMeetingToExternalEventDto")
  List<ExternalEventDto> zoomMeetingListToExternalEventDtoList(List<ZoomMeeting> meetings);

  @Named("zoomMeetingToExternalEventDto")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "thirdPartyId", source = "id")
  @Mapping(target = "eventAPIProvider", expression = "java(setZoomEventAPIProvider())")
  @Mapping(target = "subject", source = "topic")
  @Mapping(target = "startDateTime", source = "startTime")
  @Mapping(target = "endDateTime", source = "zoomMeeting", qualifiedByName = "getZoomEventEndDateTime")
  @Mapping(target = "onlineMeetingURL", source = "joinUrl")
  ExternalEventDto zoomMeetingToExternalEventDto(ZoomMeeting zoomMeeting);

  default EventAPIProvider setZoomEventAPIProvider() {
    return EventAPIProvider.ZOOM;
  }

  @Named("getZoomEventEndDateTime")
  default String getZoomEventEndDateTime(ZoomMeeting zoomMeeting) {
    if (zoomMeeting.getStartTime() != null) {
      LocalDateTime startDate = LocalDateTime.parse(zoomMeeting.getStartTime(), DateTimeFormatter.ISO_DATE_TIME);
      LocalDateTime endDate = startDate.plusMinutes(zoomMeeting.getDuration());
      return endDate.toString();
    } else {
      return null;
    }
  }

  @Mapping(target = "id", source = "thirdPartyId")
  @Mapping(target = "topic", source = "subject")
  @Mapping(target = "startTime", source = "startDateTime")
  @Mapping(target = "joinUrl", source = "onlineMeetingURL")
  @Mapping(target = "duration", source = "zoomEventDto", qualifiedByName = "getZoomMeetingDuration")
  ZoomMeeting zoomEventDtoToZoomMeeting(ExternalEventDto zoomEventDto);

  @Named("getZoomMeetingDuration")
  default long getZoomMeetingDuration(ExternalEventDto zoomEventDto) {
    if (zoomEventDto.getStartDateTime() != null && zoomEventDto.getEndDateTime() != null) {
      LocalDateTime startDate = LocalDateTime.parse(
          zoomEventDto.getStartDateTime(),
          DateTimeFormatter.ISO_DATE_TIME
      );
      LocalDateTime endDate = LocalDateTime.parse(
          zoomEventDto.getEndDateTime(),
          DateTimeFormatter.ISO_DATE_TIME
      );
      return Duration.between(startDate, endDate).toMinutes();
    } else {
      return 0;
    }
  }

  @Mapping(target = "thirdPartyConfiguration", ignore = true)
  ExternalCalendar externalCalendarDtoToExternalCalendar(ExternalCalendarDto externalCalendarDto);

  @Mapping(target = "thirdPartyConfiguration", ignore = true)
  ExternalCalendarDto externalCalendarToExternalCalendarDto (ExternalCalendar externalCalendar);

  List<ExternalCalendar> externalCalendarDtoListToExternalCalendarList(List<ExternalCalendarDto> externalCalendarDto);

  List<ExternalCalendarDto> externalCalendarListToExternalCalendarDtoList(List<ExternalCalendar> externalCalendar);

  ThirdPartyConfigurationDto thirdPartyConfigurationToThirdPartyConfigurationDto(ThirdPartyConfiguration thirdPartyConfiguration);

  ThirdPartyConfiguration thirdPartyConfigurationDtoToThirdPartyConfiguration(ThirdPartyConfigurationDto thirdPartyConfiguration);

  List<ThirdPartyConfigurationDto> thirdPartyConfigurationListToThirdPartyConfigurationDtoList(List<ThirdPartyConfiguration> thirdPartyConfiguration);

  List<ThirdPartyConfiguration> thirdPartyConfigurationDtoListToThirdPartyConfigurationList(List<ThirdPartyConfigurationDto> thirdPartyConfiguration);
}
