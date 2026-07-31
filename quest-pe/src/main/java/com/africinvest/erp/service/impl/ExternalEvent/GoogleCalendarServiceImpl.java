package com.africinvest.erp.service.impl.ExternalEvent;

import com.africinvest.erp.converters.mappers.externalEvent.CommonCalendarMapper;
import com.africinvest.erp.converters.mappers.externalEvent.ThirdPartyExternalEventMapper;
import com.africinvest.erp.domain.thirdParty.ExternalCalendar;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.dto.apiConfiguration.ZoomCredentials;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.thirdParty.ExternalCalendarRepository;
import com.africinvest.erp.service.ExternalEvent.IExternalEventService;
import com.africinvest.utils.constants.DateFormatConstants;
import com.google.api.client.auth.oauth2.AuthorizationCodeRequestUrl;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.CalendarScopes;
import com.google.api.services.calendar.model.*;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@Qualifier("googleCalendarImpl")
@RequiredArgsConstructor
public class GoogleCalendarServiceImpl implements IExternalEventService {

  private static final String APPLICATION_NAME = "Google Calendar API Java Quickstart";
  private static HttpTransport httpTransport;
  private static com.google.api.services.calendar.Calendar client;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
  @Lazy
  private final ExternalCalendarRepository externalCalendarRepository;
  private final ThirdPartyExternalEventMapper externalEventMapper;
  private final CommonCalendarMapper commonCalendarMapper;
  @Value("${calendar.api.googleRedirectURI:#{null}}")
  private String googleRedirectURI;
  private GoogleAuthorizationCodeFlow flow;
  private Credential credential;
  private GoogleClientSecrets clientSecrets;
  private String authCode;

  @Override
  public EventAPIProvider getProvider() {
    return EventAPIProvider.GOOGLE;
  }

  @Override
  public ExternalEventDto createEvent(ExternalEventDto newEvent)
      throws GeneralSecurityException, IOException {

    LocalDateTime dateTime = LocalDateTime.parse(newEvent.getStartDateTime());

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateFormatConstants.ISO_LOCAL);
    String formattedDateTime = dateTime.format(formatter);

    LocalDateTime dateTime1 = LocalDateTime.parse(newEvent.getEndDateTime());

    DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern(DateFormatConstants.ISO_LOCAL);
    String formattedDateTime1 = dateTime1.format(formatter);

    DateTime startDateTime = new DateTime(formattedDateTime + "Z");
    DateTime endDateTime = new DateTime(formattedDateTime1 + "Z");
    Event event = new Event()
        .setSummary(newEvent.getSubject())
        .setLocation(newEvent.getLocation());

    EventDateTime start = new EventDateTime()
        .setDateTime(startDateTime)
        .setTimeZone("Europe/London");
    event.setStart(start);

    EventDateTime end = new EventDateTime()
        .setDateTime(endDateTime)
        .setTimeZone("Europe/London");
    event.setEnd(end);

    ConferenceSolutionKey conferenceSolutionKey = new ConferenceSolutionKey().setType(
        "hangoutsMeet");
    CreateConferenceRequest createRequest = new CreateConferenceRequest()
        .setRequestId("xxsdswwadx")
        .setConferenceSolutionKey(conferenceSolutionKey);
    ConferenceData conferenceData = new ConferenceData()
        .setCreateRequest(createRequest);
    event.setConferenceData(conferenceData);

    String[] recurrence = new String[]{"RRULE:FREQ=DAILY;COUNT=1"};
    event.setRecurrence(Arrays.asList(recurrence));

    List<String> newAttendeesList = new ArrayList<>();
    newAttendeesList = newEvent.getEventAttendees();
    List<EventAttendee> listOfNewAttendees = new ArrayList<>();
    for (String attendeeEmail : newAttendeesList) {
      EventAttendee newAttendee = new EventAttendee();
      newAttendee.setEmail(attendeeEmail);
      listOfNewAttendees.add(newAttendee);
    }
    event.setAttendees(listOfNewAttendees);
    Event googleEvent = client
        .events()
        .insert(newEvent.getThirdPartyConfiguration().getPrimaryCalendar().getId(), event)
        .setConferenceDataVersion(1)
        .execute();
    return externalEventMapper.googleEventToExternalEventDto(googleEvent, newEvent.getCalendarId());
  }

  @Override
  public ExternalEventDto createEventWithoutLink(ExternalEventDto newEvent)
      throws GeneralSecurityException, IOException {
    try {
      ExternalCalendar externalCalendar = externalCalendarRepository.findBy_Id(newEvent.getExternalCalendarId());

      LocalDateTime dateTime = LocalDateTime.parse(newEvent.getStartDateTime());

      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateFormatConstants.ISO_LOCAL);
      String formattedDateTime = dateTime.format(formatter);

      LocalDateTime dateTime1 = LocalDateTime.parse(newEvent.getEndDateTime());

      DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern(DateFormatConstants.ISO_LOCAL);
      String formattedDateTime1 = dateTime1.format(formatter);

      DateTime startDateTime = new DateTime(formattedDateTime + "Z");
      DateTime endDateTime = new DateTime(formattedDateTime1 + "Z");
      Event event = new Event()
          .setSummary(newEvent.getSubject())
          .setLocation(newEvent.getLocation());

      EventDateTime start = new EventDateTime()
          .setDateTime(startDateTime)
          .setTimeZone("Europe/London");
      event.setStart(start);

      EventDateTime end = new EventDateTime()
          .setDateTime(endDateTime)
          .setTimeZone("Europe/London");
      event.setEnd(end);

      String[] recurrence = new String[]{"RRULE:FREQ=DAILY;COUNT=1"};
      event.setRecurrence(Arrays.asList(recurrence));

      List<String> newAttendeesList = new ArrayList<>();
      newAttendeesList = newEvent.getEventAttendees();
      List<EventAttendee> listOfNewAttendees = new ArrayList<>();
      for (String attendeeEmail : newAttendeesList) {
        EventAttendee newAttendee = new EventAttendee();
        newAttendee.setEmail(attendeeEmail);
        listOfNewAttendees.add(newAttendee);
      }
      event.setAttendees(listOfNewAttendees);
      if (newEvent.getOnlineMeetingURL() != null) {
        event.setLocation(newEvent.getOnlineMeetingURL());
      }

      Event googleEvent = client
          .events()
          .insert(externalCalendar.getApiId(), event)
          .execute();
      ExternalEventDto externalEventDto = externalEventMapper.googleEventToExternalEventDto(googleEvent, newEvent.getCalendarId());
      externalEventDto.setExternalCalendarId(externalCalendar.getId());
      return externalEventDto;
    } catch (Exception e) {
      return externalEventMapper.googleEventToExternalEventDto(null, newEvent.getCalendarId());
    }
  }

  public List<CommonCalendar> getCalendarsList(String calenderApiCode, String redirectURL) throws Exception {
    try {
      TokenResponse response = flow.newTokenRequest(calenderApiCode).setRedirectUri(redirectURL).execute();
      credential = flow.createAndStoreCredential(response, "userID");
      client = new com.google.api.services.calendar.Calendar.Builder(httpTransport, JSON_FACTORY, credential).setApplicationName(
          APPLICATION_NAME).build();
      CalendarList calendarList;
      String pageToken = null;
      List<CalendarListEntry> items;
      do {
        calendarList = client
            .calendarList()
            .list()
            .setPageToken(pageToken)
            .execute();

        items = calendarList
            .getItems()
            .stream()
            .filter(cal ->
                !cal.getSummary().equals("Birthdays")
                    && !cal.getSummary().equals("Holidays in Tunisia")
            )
            .toList();

        pageToken = calendarList.getNextPageToken();
      } while (pageToken != null);
      return commonCalendarMapper.googleCalendarListToCommonCalendarList(items);
    } catch (Exception e) {
      throw e;
    }
  }

  public String authorize(String redirectURL, ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws GeneralSecurityException, IOException {
    AuthorizationCodeRequestUrl authorizationUrl;

    try {
      Map<String, String> credentialsMap = this.getCredentialsData(thirdPartyConfigurationDto.getConfiguration());
      String clientId = credentialsMap.getOrDefault("clientId", "");
      String clientSecret = credentialsMap.getOrDefault("clientSecret", "");

      GoogleClientSecrets.Details web = new GoogleClientSecrets.Details();
      web.setClientId(clientId);
      web.setClientSecret(clientSecret);
      clientSecrets = new GoogleClientSecrets().setWeb(web);
      httpTransport = GoogleNetHttpTransport.newTrustedTransport();
      flow = new GoogleAuthorizationCodeFlow.Builder(httpTransport, JSON_FACTORY, clientSecrets,
          Collections.singleton(CalendarScopes.CALENDAR)).build();
    } catch (UserNotFoundException e) {
      throw new RuntimeException(e);
    }

    authorizationUrl = flow.newAuthorizationUrl().setRedirectUri(redirectURL);

    return authorizationUrl.build();
  }

  private Map<String, String> getCredentialsData(String credentialsData)
      throws IOException, UserNotFoundException {

    Map<String, String> clientData = new HashMap<>();

    Gson gson = new Gson();
    JsonObject jsonObject = gson.fromJson(credentialsData, JsonObject.class);
    JsonObject webObject = jsonObject.getAsJsonObject("web");

    String clientId = webObject.get("client_id").getAsString();
    String clientSecret = webObject.get("client_secret").getAsString();

    clientData.put("clientId", clientId);
    clientData.put("clientSecret", clientSecret);
    return clientData;
  }

  @Override
  public List<CommonCalendar> listCalendars() throws GeneralSecurityException, IOException {
    return null;
  }

  @Override
  public Map<String, String> createZoomCredentialsJsonFile(ZoomCredentials microsoft, String zoomCredentialsDirectoryPath,
      String zoomCredentialsFileName) throws IOException {
    return Map.of();
  }

  @Override
  public void saveZoomCredentials(ZoomCredentials zoomCredentials) throws IOException {

  }

  @Override
  public void deleteEvent(String thirdPartyEventId, ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws GeneralSecurityException, IOException {
    client
        .events()
        .delete(thirdPartyConfigurationDto.getPrimaryCalendar().getId(), thirdPartyEventId)
        .execute();
  }

  @Override
  public void updateEvent(ExternalEventDto updateEvent)
      throws GeneralSecurityException, IOException {
    ExternalCalendar externalCalendar = externalCalendarRepository.findBy_Id(updateEvent.getExternalCalendarId());
    Event event = client
        .events()
        .get(externalCalendar.getApiId(), updateEvent.getThirdPartyId())
        .execute();

    //UPDATE ATTENDEES LIST
    List<String> newAttendeesList = new ArrayList<>();
    newAttendeesList = updateEvent.getEventAttendees();
    List<EventAttendee> listOfNewAttendees = new ArrayList<>();
    for (String attendeeEmail : newAttendeesList) {
      EventAttendee newAttendee = new EventAttendee();
      newAttendee.setEmail(attendeeEmail);
      listOfNewAttendees.add(newAttendee);
    }
    event.setAttendees(listOfNewAttendees);

    //SET DATE FORMATTER
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateFormatConstants.ISO_LOCAL);

    //UPDATE START TIME
    LocalDateTime startDateTime = LocalDateTime.parse(updateEvent.getStartDateTime());
    String formattedStartDateTime = startDateTime.format(formatter);
    EventDateTime updateStart = new EventDateTime()
        .setDateTime(new DateTime(formattedStartDateTime + "Z"))
        .setTimeZone("Europe/London");
    event.setStart(updateStart);
    //UPDATE END TIME
    LocalDateTime endDateTime = LocalDateTime.parse(updateEvent.getEndDateTime());
    String formattedEndDateTime = endDateTime.format(formatter);
    EventDateTime updateEnd = new EventDateTime()
        .setDateTime(new DateTime(formattedEndDateTime + "Z"))
        .setTimeZone("Europe/London");
    event.setEnd(updateEnd);

    //ONLINE MEETING URL
    ConferenceSolutionKey conferenceSolutionKey = new ConferenceSolutionKey()
        .setType("hangoutsMeet");
    CreateConferenceRequest createRequest = new CreateConferenceRequest()
        .setRequestId("xxsdswwadx")
        .setConferenceSolutionKey(conferenceSolutionKey);
    ConferenceData conferenceData = new ConferenceData().setCreateRequest(createRequest);
    event.setConferenceData(conferenceData);

    event.setSummary(updateEvent.getSubject());
    if (updateEvent.getOnlineMeetingURL() != null) {
      event.setLocation(updateEvent.getOnlineMeetingURL());
    }
    Event googleEvent = client
        .events()
        .update(externalCalendar.getApiId(), event.getId(), event)
        .setConferenceDataVersion(1)
        .execute();
  }


  @Override
  public boolean checkValidGoogleClient() {
    if (client == null) {
      return false;
    }
    return true;
  }

  @Override
  public List<CommonCalendar> getCalendarsOptionsPerConfiguration(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    try {
      return this.getCalendarsList(this.authCode, this.googleRedirectURI);
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  @Override
  public CommonCalendar getConfigurationsPrimaryCalendar(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    CommonCalendar commonCalendar = this.getPrimaryCalendar(this.authCode, this.googleRedirectURI);
    return commonCalendar;
  }

  public CommonCalendar getPrimaryCalendar(String calenderApiCode, String redirectURL) {
    try {
      TokenResponse response = flow.newTokenRequest(calenderApiCode).setRedirectUri(redirectURL).execute();
      credential = flow.createAndStoreCredential(response, "userID");
      client = new com.google.api.services.calendar.Calendar.Builder(httpTransport, JSON_FACTORY, credential).setApplicationName(
          APPLICATION_NAME).build();
      CalendarList calendarList;
      String pageToken = null;
      List<CalendarListEntry> items;
      do {
        calendarList = client
            .calendarList()
            .list()
            .setPageToken(pageToken)
            .execute();

        items = calendarList
            .getItems()
            .stream()
            .filter(cal ->
                !cal.getSummary().equals("Birthdays")
                    && !cal.getSummary().equals("Holidays in Tunisia")
            )
            .toList();

        pageToken = calendarList.getNextPageToken();
      } while (pageToken != null);
      for (CalendarListEntry calendar : items) {
        if (calendar.getPrimary() != null && calendar.getPrimary()) {
          return commonCalendarMapper.googleCalendarToCommonCalendar(calendar);
        }
      }
      return null;
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return null;
    }
  }

  @Override
  public void storeGoogleGeneratedCode(String code, String googleRedirectURI) {
    this.authCode = code;
  }

  @Override
  public String authorizeGoogle(String redirectURL, ExternalCalendarDto externalCalendarDto)
      throws GeneralSecurityException, IOException {
    ExternalCalendar externalCalendar = externalCalendarRepository.findBy_Id(externalCalendarDto.getId());
    ThirdPartyConfiguration thirdPartyConfiguration = externalCalendar.getThirdPartyConfiguration();
    AuthorizationCodeRequestUrl authorizationUrl;
    try {

      Map<String, String> credentialsMap = this.getCredentialsData(thirdPartyConfiguration.getConfiguration());
      String clientId = credentialsMap.getOrDefault("clientId", "");
      String clientSecret = credentialsMap.getOrDefault("clientSecret", "");

      GoogleClientSecrets.Details web = new GoogleClientSecrets.Details();
      web.setClientId(clientId);
      web.setClientSecret(clientSecret);
      clientSecrets = new GoogleClientSecrets().setWeb(web);
      httpTransport = GoogleNetHttpTransport.newTrustedTransport();
      flow = new GoogleAuthorizationCodeFlow.Builder(httpTransport, JSON_FACTORY, clientSecrets,
          Collections.singleton(CalendarScopes.CALENDAR)).build();
    } catch (UserNotFoundException e) {
      throw new RuntimeException(e);
    }

    authorizationUrl = flow.newAuthorizationUrl().setRedirectUri(redirectURL);

    return authorizationUrl.build();
  }

  @Override
  public void refreshClient(String code, String googleRefreshURI) throws IOException {
    TokenResponse response = flow.newTokenRequest(code).setRedirectUri(googleRefreshURI).execute();
    credential = flow.createAndStoreCredential(response, "userID");
    client = new com.google.api.services.calendar.Calendar.Builder(httpTransport, JSON_FACTORY, credential).setApplicationName(
        APPLICATION_NAME).build();

  }
}