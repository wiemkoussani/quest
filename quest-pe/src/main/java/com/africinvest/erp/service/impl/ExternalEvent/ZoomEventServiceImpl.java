package com.africinvest.erp.service.impl.ExternalEvent;

import com.africinvest.erp.apiClients.ZoomAPI.ZoomApiClient;
import com.africinvest.erp.apiClients.ZoomAPI.ZoomMeeting;
import com.africinvest.erp.converters.mappers.externalEvent.ThirdPartyExternalEventMapper;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.dto.apiConfiguration.ZoomCredentials;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.repository.thirdParty.ThirdPartyConfigurationRepository;
import com.africinvest.erp.service.ExternalEvent.IExternalEventService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ZoomEventServiceImpl implements IExternalEventService {

  private final ZoomApiClient zoomApiClient;
  private final ThirdPartyExternalEventMapper externalEventMapper;
  private final ThirdPartyConfigurationRepository thirdPartyConfigurationRepository;

  public EventAPIProvider getProvider() {
    return EventAPIProvider.ZOOM;
  }

  @Override
  public ExternalEventDto createEvent(ExternalEventDto newEvent)
      throws IOException, GeneralSecurityException {
    ZoomMeeting meeting = zoomApiClient
        .createMeetingByConfig(externalEventMapper.zoomEventDtoToZoomMeeting(newEvent), newEvent.getThirdPartyConfiguration());
    return externalEventMapper.zoomMeetingToExternalEventDto(meeting);
  }

  @Override
  public void deleteEvent(String thirdPartyEventId, ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    zoomApiClient.deleteMeeting(thirdPartyEventId);
  }

  @Override
  public void updateEvent(ExternalEventDto updatingMeeting) {
    zoomApiClient.updateMeeting(externalEventMapper.zoomEventDtoToZoomMeeting(updatingMeeting));
  }

  @Override
  public ExternalEventDto createEventWithoutLink(ExternalEventDto newEvent) {
    ZoomMeeting meeting = zoomApiClient
        .createMeeting(externalEventMapper.zoomEventDtoToZoomMeeting(newEvent));
    meeting.setJoinUrl(newEvent.getOnlineMeetingURL());
    return externalEventMapper.zoomMeetingToExternalEventDto(meeting);
  }

  @Override
  public String authorize(String redirectURL, ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return null;
  }

  @Override
  public List<CommonCalendar> listCalendars() {
    throw new RuntimeException("Zoom Event does not work with calendars");
  }

  @Override
  public Map<String, String> createZoomCredentialsJsonFile(ZoomCredentials microsoft,
      String zoomCredentialsDirectoryPath,
      String zoomCredentialsFileName) throws IOException {

    Map<String, String> response = new HashMap<>();
    ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writeValueAsString(microsoft);

    Path directory = Path.of(zoomCredentialsDirectoryPath);
    if (!Files.exists(directory)) {
      Files.createDirectories(directory);
    }

    File file = new File(zoomCredentialsDirectoryPath, zoomCredentialsFileName);
    try (FileWriter writer = new FileWriter(file)) {
      writer.write(json);
    }

    response.put("status", "success");
    return response;

  }

  @Override
  public void saveZoomCredentials(ZoomCredentials zoomCredentials) throws IOException {
    String configContent = this.createConfigurationAsString(zoomCredentials);
    ThirdPartyConfiguration thirdPartyConfiguration = new ThirdPartyConfiguration(zoomCredentials.getConfigName(), "", configContent,
        new Date(), "ZOOM");
    thirdPartyConfigurationRepository.save(thirdPartyConfiguration);
  }

  private String createConfigurationAsString(ZoomCredentials microsoft) throws JsonProcessingException {
    ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writeValueAsString(microsoft);
    return json;

  }

  @Override
  public boolean checkValidGoogleClient() {
    return false;
  }

  @Override
  public List<CommonCalendar> getCalendarsOptionsPerConfiguration(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return List.of();
  }

  @Override
  public CommonCalendar getConfigurationsPrimaryCalendar(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return null;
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
}