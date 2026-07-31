package com.africinvest.erp.service.ExternalEvent;

import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.dto.apiConfiguration.ZoomCredentials;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Map;

public interface IExternalEventService {

  EventAPIProvider getProvider();

  ExternalEventDto createEvent(ExternalEventDto newEvent)
      throws GeneralSecurityException, IOException;

  void deleteEvent(String thirdPartyEventId, ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws GeneralSecurityException, IOException;

  void updateEvent(ExternalEventDto updateEvent)
      throws GeneralSecurityException, IOException;

  ExternalEventDto createEventWithoutLink(ExternalEventDto newEvent)
      throws GeneralSecurityException, IOException;


  String authorize(String redirectURL, ThirdPartyConfigurationDto thirdPartyConfigurationDto) throws GeneralSecurityException, IOException;


  List<CommonCalendar> listCalendars() throws GeneralSecurityException, IOException;

  Map<String, String> createZoomCredentialsJsonFile(ZoomCredentials microsoft,
      String zoomCredentialsDirectoryPath,
      String zoomCredentialsFileName) throws IOException;


  void saveZoomCredentials(ZoomCredentials zoomCredentials) throws IOException;

  boolean checkValidGoogleClient();

  List<CommonCalendar> getCalendarsOptionsPerConfiguration(ThirdPartyConfigurationDto thirdPartyConfigurationDto);

  CommonCalendar getConfigurationsPrimaryCalendar(ThirdPartyConfigurationDto thirdPartyConfigurationDto) throws Exception;

  void storeGoogleGeneratedCode(String code, String googleRedirectURI) throws IOException;

  String authorizeGoogle(String redirectURL, ExternalCalendarDto externalCalendarDto)
      throws GeneralSecurityException, IOException;

  void refreshClient(String code, String googleRefreshURI) throws IOException;
}
