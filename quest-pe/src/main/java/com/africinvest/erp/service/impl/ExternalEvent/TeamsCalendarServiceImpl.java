package com.africinvest.erp.service.impl.ExternalEvent;

import com.africinvest.erp.converters.mappers.externalEvent.CommonCalendarMapper;
import com.africinvest.erp.converters.mappers.externalEvent.ThirdPartyExternalEventMapper;
import com.africinvest.erp.domain.thirdParty.ExternalCalendar;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.dto.apiConfiguration.MicrosoftCredentials;
import com.africinvest.erp.dto.apiConfiguration.ZoomCredentials;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.repository.thirdParty.ExternalCalendarRepository;
import com.africinvest.erp.service.ExternalEvent.IExternalEventService;
import com.africinvest.utils.FileUtils;
import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.microsoft.graph.authentication.TokenCredentialAuthProvider;
import com.microsoft.graph.http.GraphServiceException;
import com.microsoft.graph.models.*;
import com.microsoft.graph.models.Calendar;
import com.microsoft.graph.options.HeaderOption;
import com.microsoft.graph.options.Option;
import com.microsoft.graph.requests.CalendarCollectionPage;
import com.microsoft.graph.requests.GraphServiceClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
@Qualifier("teamsCalendarImpl")
@RequiredArgsConstructor
public class TeamsCalendarServiceImpl implements IExternalEventService {

  public static final int REMINDER_MINUTES_BEFORE_START = 15;

  @Value("${microsoft.credentials.directory.path:#{null}}")
  private final String MICROSOFT_CREDENTIALS_DIRECTORY_PATH;
  @Value("${microsoft.credentials.filename:#{null}}")
  private final String MICROSOFT_CREDENTIALS_FILE_NAME;
  private final CommonCalendarMapper commonCalendarMapper;
  private final ThirdPartyExternalEventMapper externalEventMapper;
  @Lazy
  private final ExternalCalendarRepository externalCalendarRepository;
  private String TENANT_ID;
  private String CLIENT_SECRET;
  private String CLIENT_ID;
  private String AZURE_USERNAME;

  @Override
  public EventAPIProvider getProvider() {
    return EventAPIProvider.MICROSOFT;
  }

  @Override
  public ExternalEventDto createEvent(ExternalEventDto microsoftEventDto) {

    Map<String, String> credentialsMap = this.getClientData(microsoftEventDto.getThirdPartyConfiguration().getConfiguration());
    String clientId = credentialsMap.getOrDefault("clientId", "");
    String clientSecret = credentialsMap.getOrDefault("clientSecret", "");
    String tenantId = credentialsMap.getOrDefault("tenantId", "");
    String username = credentialsMap.getOrDefault("username", "");

    List<String> scopess = new ArrayList<>();
    scopess.add("https://graph.microsoft.com/.default");
    final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
        .clientId(clientId)
        .clientSecret(clientSecret)
        .tenantId(tenantId)
        .build();

    final TokenCredentialAuthProvider tokenCredentialAuthProvider =
        new TokenCredentialAuthProvider(scopess, clientSecretCredential);

    GraphServiceClient graphClient = GraphServiceClient
        .builder()
        .authenticationProvider(tokenCredentialAuthProvider)
        .buildClient();

    LinkedList<Option> requestOptions = new LinkedList<Option>();
    requestOptions.add(
        new HeaderOption(
            "Prefer",
            "outlook.timezone=\"W. Central Africa Standard Time\""
        )
    );

    Event event = new Event();
    event.subject = microsoftEventDto.getSubject();
    ItemBody body = new ItemBody();
    DateTimeTimeZone start = new DateTimeTimeZone();
    start.dateTime = microsoftEventDto.getStartDateTime();
    start.timeZone = "W. Central Africa Standard Time";
    event.start = start;
    DateTimeTimeZone end = new DateTimeTimeZone();
    end.dateTime = microsoftEventDto.getEndDateTime();
    end.timeZone = "W. Central Africa Standard Time";
    event.end = end;
    Location location = new Location();
    location.displayName = microsoftEventDto.getLocation();
    event.location = location;

    LinkedList<Attendee> attendeesList = new LinkedList<Attendee>();
    for (String attendee : microsoftEventDto.getEventAttendees()) {

      Attendee attendees = new Attendee();
      EmailAddress emailAddress = new EmailAddress();
      emailAddress.address = attendee;
      emailAddress.name = attendee;
      attendees.emailAddress = emailAddress;
      attendees.type = AttendeeType.REQUIRED;
      attendeesList.add(attendees);
    }
    event.attendees = attendeesList;

    event.allowNewTimeProposals = true;
    event.isOnlineMeeting = true;
    event.onlineMeetingProvider = OnlineMeetingProviderType.TEAMS_FOR_BUSINESS;
    event.reminderMinutesBeforeStart = REMINDER_MINUTES_BEFORE_START;
    event.isReminderOn = true;
    String calendarId = microsoftEventDto.getThirdPartyConfiguration() != null &&
        microsoftEventDto.getThirdPartyConfiguration().getPrimaryCalendar() != null ?
        microsoftEventDto.getThirdPartyConfiguration().getPrimaryCalendar().getId() : null;
    Event creatdEvent = graphClient
        .users(username)
        .calendars(calendarId)
        .events()
        .buildRequest(requestOptions)
        .post(event);

    return externalEventMapper.microsoftEventToExternalEventDto(creatdEvent,
        microsoftEventDto.getCalendarId());
  }

  @Override
  public void updateEvent(ExternalEventDto microsoftEventDto) {
    ExternalCalendar externalCalendar = externalCalendarRepository.findBy_Id(microsoftEventDto.getExternalCalendarId());
    ThirdPartyConfiguration thirdPartyConfiguration = externalCalendar.getThirdPartyConfiguration();

    Map<String, String> credentialsMap = this.getClientData(microsoftEventDto.getThirdPartyConfiguration().getConfiguration());
    String clientId = credentialsMap.getOrDefault("clientId", "");
    String clientSecret = credentialsMap.getOrDefault("clientSecret", "");
    String tenantId = credentialsMap.getOrDefault("tenantId", "");
    String username = credentialsMap.getOrDefault("username", "");

    List<String> scopess = new ArrayList<>();
    scopess.add("https://graph.microsoft.com/.default");
    final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
        .clientId(clientId)
        .clientSecret(clientSecret)
        .tenantId(tenantId)
        .build();

    final TokenCredentialAuthProvider tokenCredentialAuthProvider =
        new TokenCredentialAuthProvider(scopess, clientSecretCredential);

    GraphServiceClient graphClient = GraphServiceClient
        .builder()
        .authenticationProvider(tokenCredentialAuthProvider)
        .buildClient();

    Event event = graphClient
        .users(username)
        .events(microsoftEventDto.getThirdPartyId())
        .buildRequest()
        .get();

    event.subject = microsoftEventDto.getSubject();
    DateTimeTimeZone start = new DateTimeTimeZone();
    start.dateTime = microsoftEventDto.getStartDateTime();
    start.timeZone = "GMT Standard Time";
    event.start = start;
    DateTimeTimeZone end = new DateTimeTimeZone();
    end.dateTime = microsoftEventDto.getEndDateTime();
    end.timeZone = "GMT Standard Time";
    event.end = end;
    Location location = new Location();
    location.displayName = microsoftEventDto.getLocation();
    event.location = location;

    LinkedList<Attendee> attendeesList = new LinkedList<Attendee>();
    for (String attendee : microsoftEventDto.getEventAttendees()) {

      Attendee attendees = new Attendee();
      EmailAddress emailAddress = new EmailAddress();
      emailAddress.address = attendee;
      emailAddress.name = attendee;
      attendees.emailAddress = emailAddress;
      attendees.type = AttendeeType.REQUIRED;
      attendeesList.add(attendees);
    }
    event.attendees = attendeesList;
    if (microsoftEventDto.getOnlineMeetingURL() != null) {
      ItemBody body = new ItemBody();
      body.contentType = BodyType.TEXT;  // or BodyType.HTML for HTML content
      body.content = microsoftEventDto.getOnlineMeetingURL();
      event.body = body;
    }
    graphClient
        .users(username)
        .calendars(externalCalendar.getApiId())
        .events(microsoftEventDto.getThirdPartyId())
        .buildRequest()
        .patch(event);

  }

  @Override
  public ExternalEventDto createEventWithoutLink(ExternalEventDto microsoftEventDto) {

    ExternalCalendar externalCalendar = externalCalendarRepository.findBy_Id(microsoftEventDto.getExternalCalendarId());
    ThirdPartyConfiguration thirdPartyConfiguration = externalCalendar.getThirdPartyConfiguration();

    Map<String, String> credentialsMap = this.getClientData(thirdPartyConfiguration.getConfiguration());
    String clientId = credentialsMap.getOrDefault("clientId", "");
    String clientSecret = credentialsMap.getOrDefault("clientSecret", "");
    String tenantId = credentialsMap.getOrDefault("tenantId", "");
    String username = credentialsMap.getOrDefault("username", "");

    List<String> scopess = new ArrayList<>();
    scopess.add("https://graph.microsoft.com/.default");
    final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
        .clientId(clientId)
        .clientSecret(clientSecret)
        .tenantId(tenantId)
        .build();

    final TokenCredentialAuthProvider tokenCredentialAuthProvider =
        new TokenCredentialAuthProvider(scopess, clientSecretCredential);

    GraphServiceClient graphClient = GraphServiceClient
        .builder()
        .authenticationProvider(tokenCredentialAuthProvider)
        .buildClient();

    LinkedList<Option> requestOptions = new LinkedList<Option>();
    requestOptions.add(
        new HeaderOption(
            "Prefer",
            "outlook.timezone=\"W. Central Africa Standard Time\""
        )
    );

    Event event = new Event();
    event.subject = microsoftEventDto.getSubject();

    DateTimeTimeZone start = new DateTimeTimeZone();
    start.dateTime = microsoftEventDto.getStartDateTime();
    start.timeZone = "W. Central Africa Standard Time";
    event.start = start;
    DateTimeTimeZone end = new DateTimeTimeZone();
    end.dateTime = microsoftEventDto.getEndDateTime();
    end.timeZone = "W. Central Africa Standard Time";
    event.end = end;
    Location location = new Location();
    location.displayName = microsoftEventDto.getOnlineMeetingURL();
    event.location = location;

    LinkedList<Attendee> attendeesList = new LinkedList<Attendee>();
    for (String attendee : microsoftEventDto.getEventAttendees()) {

      Attendee attendees = new Attendee();
      EmailAddress emailAddress = new EmailAddress();
      emailAddress.address = attendee;
      emailAddress.name = attendee;
      attendees.emailAddress = emailAddress;
      attendees.type = AttendeeType.REQUIRED;
      attendeesList.add(attendees);
    }
    event.attendees = attendeesList;

    event.allowNewTimeProposals = true;

    event.reminderMinutesBeforeStart = REMINDER_MINUTES_BEFORE_START;
    event.isReminderOn = true;
    if (microsoftEventDto.getOnlineMeetingURL() != null) {
      ItemBody body = new ItemBody();
      body.contentType = BodyType.TEXT;  // or BodyType.HTML for HTML content
      body.content = microsoftEventDto.getOnlineMeetingURL();
      event.body = body;
    }
    Event creatdEvent = graphClient
        .users(username)
        .calendars(externalCalendar.getApiId())
        .events()
        .buildRequest(requestOptions)
        .post(event);

    ExternalEventDto externalEventDto = externalEventMapper.microsoftEventToExternalEventDto(creatdEvent,
        externalCalendar.getApiId());
    externalEventDto.setExternalCalendarId(externalCalendar.getId());
    return externalEventDto;
  }

  @Override
  public String authorize(String redirectURL, ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return null;
  }


  @Override
  public void deleteEvent(String thirdPartyEventId, ThirdPartyConfigurationDto thirdPartyConfigurationDto) {

    Map<String, String> credentialsMap = this.getClientData(thirdPartyConfigurationDto.getConfiguration());
    String clientId = credentialsMap.getOrDefault("clientId", "");
    String clientSecret = credentialsMap.getOrDefault("clientSecret", "");
    String tenantId = credentialsMap.getOrDefault("tenantId", "");
    String username = credentialsMap.getOrDefault("username", "");

    List<String> scopess = new ArrayList<>();
    scopess.add("https://graph.microsoft.com/.default");
    final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
        .clientId(clientId)
        .clientSecret(clientSecret)
        .tenantId(tenantId)
        .build();

    final TokenCredentialAuthProvider tokenCredentialAuthProvider =
        new TokenCredentialAuthProvider(scopess, clientSecretCredential);

    GraphServiceClient graphClient = GraphServiceClient
        .builder()
        .authenticationProvider(tokenCredentialAuthProvider)
        .buildClient();

    graphClient
        .users(username)
        .calendars(thirdPartyConfigurationDto.getPrimaryCalendar().getId())
        .events(thirdPartyEventId)
        .cancel(EventCancelParameterSet.newBuilder().build())
        .buildRequest()
        .post();
  }

  @Override
  public List<CommonCalendar> listCalendars() {
    try {
      if (!this.checkCredentialsExistence()) {
        this.loadCredentialsFromFile(MICROSOFT_CREDENTIALS_DIRECTORY_PATH
            + MICROSOFT_CREDENTIALS_FILE_NAME);
      }
      List<String> scopes = new ArrayList<>();
      scopes.add("https://graph.microsoft.com/.default");
      final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
          .clientId(CLIENT_ID)
          .clientSecret(CLIENT_SECRET)
          .tenantId(TENANT_ID)
          .build();

      final TokenCredentialAuthProvider tokenCredentialAuthProvider = new TokenCredentialAuthProvider(
          scopes, clientSecretCredential);

      final GraphServiceClient graphClient =
          GraphServiceClient
              .builder()
              .authenticationProvider(tokenCredentialAuthProvider)
              .buildClient();

      LinkedList<Option> requestOptions = new LinkedList<Option>();
      requestOptions.add(
          new HeaderOption("Prefer", "outlook.timezone=\"W. Central Africa Standard Time\""));

      CalendarCollectionPage calendars = graphClient
          .users(AZURE_USERNAME)
          .calendars()
          .buildRequest()
          .filter("name ne 'Birthdays' and name ne 'United States holidays'")
          .get();

      return calendars != null
          ? commonCalendarMapper.microsoftCalendarListToCommonCalendarList(calendars.getCurrentPage())
          : new ArrayList<>();
    } catch (GraphServiceException e) {
      System.err.println("Graph API error: " + e.getMessage());
      throw e;
    } catch (Exception e) {
      System.err.println("An unexpected error occurred: " + e.getMessage());
      throw e;
    }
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
  public boolean checkValidGoogleClient() {
    return false;
  }


  private void loadCredentialsFromFile(String credentialsFilePath) {
    Optional<MicrosoftCredentials> optionalCredentials = readCredentialsFromFile(
        credentialsFilePath);
    if (optionalCredentials.isPresent()) {
      MicrosoftCredentials credentials = optionalCredentials.get();
      this.TENANT_ID = credentials.getTenantId();
      this.CLIENT_ID = credentials.getClientId();
      this.CLIENT_SECRET = credentials.getSecret();
      this.AZURE_USERNAME = credentials.getUsername();
    } else {
      throw new RuntimeException("Microsoft Credentials not found!");
    }
  }

  private Optional<MicrosoftCredentials> readCredentialsFromFile(String filePath) {
    if (Files.exists(Path.of(filePath))) {
      try {
        return Optional.of(FileUtils.readJsonFile(filePath, MicrosoftCredentials.class));
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
    return Optional.empty();
  }

  private boolean checkCredentialsExistence() {
    return CLIENT_ID != null
        && TENANT_ID != null
        && CLIENT_SECRET != null
        && AZURE_USERNAME != null;
  }

  @Override
  public List<CommonCalendar> getCalendarsOptionsPerConfiguration(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    try {

      Map<String, String> credentialsMap = this.getClientData(thirdPartyConfigurationDto.getConfiguration());
      String clientId = credentialsMap.getOrDefault("clientId", "");
      String clientSecret = credentialsMap.getOrDefault("clientSecret", "");
      String tenantId = credentialsMap.getOrDefault("tenantId", "");
      String username = credentialsMap.getOrDefault("username", "");

      List<String> scopes = new ArrayList<>();
      scopes.add("https://graph.microsoft.com/.default");
      final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
          .clientId(clientId)
          .clientSecret(clientSecret)
          .tenantId(tenantId)
          .build();

      final TokenCredentialAuthProvider tokenCredentialAuthProvider = new TokenCredentialAuthProvider(
          scopes, clientSecretCredential);

      final GraphServiceClient graphClient =
          GraphServiceClient
              .builder()
              .authenticationProvider(tokenCredentialAuthProvider)
              .buildClient();

      LinkedList<Option> requestOptions = new LinkedList<Option>();
      requestOptions.add(
          new HeaderOption("Prefer", "outlook.timezone=\"W. Central Africa Standard Time\""));

      CalendarCollectionPage calendars = graphClient
          .users(username)
          .calendars()
          .buildRequest()
          .filter("name ne 'Birthdays' and name ne 'United States holidays'")
          .get();

      return calendars != null
          ? commonCalendarMapper.microsoftCalendarListToCommonCalendarList(calendars.getCurrentPage())
          : new ArrayList<>();
    } catch (GraphServiceException e) {
      System.err.println("Graph API error: " + e.getMessage());
      throw e;
    } catch (Exception e) {
      System.err.println("An unexpected error occurred: " + e.getMessage());
      throw e;
    }
  }

  @Override
  public CommonCalendar getConfigurationsPrimaryCalendar(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    CommonCalendar commonCalendar = this.getPrimaryCalendarFromApiUsingSpecificConfig(thirdPartyConfigurationDto);
    return commonCalendar;
  }

  private CommonCalendar getPrimaryCalendarFromApiUsingSpecificConfig(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    try {

      List<String> scopes = new ArrayList<>();
      scopes.add("https://graph.microsoft.com/.default");

      Map<String, String> credentialsMap = this.getClientData(thirdPartyConfigurationDto.getConfiguration());
      String clientId = credentialsMap.getOrDefault("clientId", "");
      String clientSecret = credentialsMap.getOrDefault("clientSecret", "");
      String tenantId = credentialsMap.getOrDefault("tenantId", "");
      String username = credentialsMap.getOrDefault("username", "");

      final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
          .clientId(clientId)
          .clientSecret(clientSecret)
          .tenantId(tenantId)
          .build();

      final TokenCredentialAuthProvider tokenCredentialAuthProvider = new TokenCredentialAuthProvider(
          scopes, clientSecretCredential);

      final GraphServiceClient graphClient =
          GraphServiceClient
              .builder()
              .authenticationProvider(tokenCredentialAuthProvider)
              .buildClient();

      LinkedList<Option> requestOptions = new LinkedList<Option>();
      requestOptions.add(
          new HeaderOption("Prefer", "outlook.timezone=\"W. Central Africa Standard Time\""));

      CalendarCollectionPage calendars = graphClient
          .users(username)
          .calendars()
          .buildRequest()
          .filter("name ne 'Birthdays' and name ne 'United States holidays'")
          .get();

      for (Calendar calendar : calendars.getCurrentPage()) {
        if (Boolean.TRUE.equals(calendar.isDefaultCalendar)) {
          return commonCalendarMapper.microsoftCalendarToCommonCalendar(calendar);
        }
      }
      return null;
    } catch (GraphServiceException e) {
      System.err.println("Graph API error: " + e.getMessage());
      throw e;
    } catch (Exception e) {
      System.err.println("An unexpected error occurred: " + e.getMessage());
      throw e;
    }
  }

  @Override
  public void storeGoogleGeneratedCode(String code, String googleRedirectURI) {

  }

  @Override
  public String authorizeGoogle(String redirectURL, ExternalCalendarDto externalCalendarDto) {
    return "";
  }

  @Override
  public void refreshClient(String code, String googleRefreshURI) {

  }

  private Map<String, String> getClientData(String fileContent) {
    Map<String, String> clientData = new HashMap<>();
    Gson gson = new Gson();
    JsonObject jsonObject = gson.fromJson(fileContent, JsonObject.class);

    String clientId = jsonObject.get("clientId").getAsString();
    String clientSecret = jsonObject.get("secret").getAsString();
    String tenantId = jsonObject.get("tenantId").getAsString();
    String username = jsonObject.get("username").getAsString();

    clientData.put("clientId", clientId);
    clientData.put("clientSecret", clientSecret);
    clientData.put("tenantId", tenantId);
    clientData.put("username", username);

    return clientData;
  }

}
