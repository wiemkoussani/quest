package com.africinvest.erp.controller.apiConfiguration;

import com.africinvest.erp.controller.calendar.GoogleResponseDto;
import com.africinvest.erp.domain.crm.GoogleContact;
import com.africinvest.erp.dto.ExternalEvent.CommonCalendar;
import com.africinvest.erp.dto.ExternalEvent.EventAPIProvider;
import com.africinvest.erp.dto.ExternalEvent.ExternalEventDto;
import com.africinvest.erp.dto.apiConfiguration.MicrosoftCredentials;
import com.africinvest.erp.dto.apiConfiguration.ZoomCredentials;
import com.africinvest.erp.dto.thirdParty.ExternalCalendarDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.repository.thirdParty.ThirdPartyConfigurationRepository;
import com.africinvest.erp.service.Crm.IGoogleContactService;
import com.africinvest.erp.service.Crm.IOutlookContactService;
import com.africinvest.erp.service.impl.ExternalEvent.ExternalEventServiceFactory;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/erp/api-configuration")
@CrossOrigin("*")
@RequiredArgsConstructor
public class ApiConfigurationController {


  @Value("${calendar.api.googleRedirectURI:#{null}}")
  private String googleRedirectURI;
  @Value("${calendar.api.googleRefreshURI:#{null}}")
  private String googleRefreshURI;
  @Value("${contact.api.googleRedirectURI:#{null}}")
  private String contactGoogleRedirectURI;
  @Value("${credentials.file.path:#{null}}")
  private String GOOGLE_CREDENTIALS_FILE_PATH;
  @Value("${contact.credentials.file.path:#{null}}")
  private String GOOGLE_CONTACT_CREDENTIALS_FILE_PATH;
  @Value("${credentials.dir.path:#{null}}")
  private String GOOGLE_CREDENTIALS_DIR_PATH;
  @Value("${zoom.credentials.directory.path:#{null}}")
  private String ZOOM_CREDENTIALS_DIRECTORY_PATH;
  @Value("${zoom.credentials.filename:#{null}}")
  private String ZOOM_CREDENTIALS_FILE_NAME;
  @Value("${microsoft.credentials.directory.path:#{null}}")
  private String MICROSOFT_CREDENTIALS_DIRECTORY_PATH;
  @Value("${microsoft.credentials.filename:#{null}}")
  private String MICROSOFT_CREDENTIALS_FILE_NAME;

  private final ExternalEventServiceFactory externalEventServiceFactory;
  private final IGoogleContactService googleContactService;
  private final IOutlookContactService outlookContactService;
  private final ThirdPartyConfigurationRepository thirdPartyConfigurationRepository;


  @PostMapping("/calendar")
  public ResponseEntity<GoogleResponseDto> googleConnectionStatus(@RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws Exception {
    String authorizationUrl = externalEventServiceFactory
        .getService(EventAPIProvider.GOOGLE).authorize(googleRedirectURI, thirdPartyConfigurationDto);
    GoogleResponseDto googleResponseDto = new GoogleResponseDto();
    googleResponseDto.setHttpLink(authorizationUrl);
    return new ResponseEntity<>(googleResponseDto, HttpStatus.OK);
  }

  @GetMapping(value = "/calendar", params = "code")
  public ResponseEntity<String> oauth2Callback(@RequestParam(value = "code") String code, Model model) {
    try {
      externalEventServiceFactory
          .getService(EventAPIProvider.GOOGLE).
          storeGoogleGeneratedCode(code, googleRedirectURI);
    } catch (Exception e) {
      return new ResponseEntity<>("Error", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return new ResponseEntity<>("Successfully authorized, please consider closing the window", HttpStatus.OK);
  }

  @PostMapping("/google/credentials")
  public void uploadGoogleCredentialsJSONFile(@RequestParam("file") MultipartFile file,
      Principal principal) throws GeneralSecurityException {
    googleContactService.uploadGoogleCredentialsJSONFile(file, principal, GOOGLE_CREDENTIALS_DIR_PATH, GOOGLE_CREDENTIALS_FILE_PATH);
  }

  @PostMapping("/save/google/credentials")
  public void saveGoogleCredentialsJSONFile(@RequestParam("file") MultipartFile file, @RequestParam("configName") String configName,
      Principal principal) throws GeneralSecurityException {
    googleContactService.saveGoogleCredentials(file, configName, principal);
  }

  @PostMapping("/google/contact/credentials")
  public void uploadGoogleContactCredentialsJSONFile(@RequestParam("file") MultipartFile file, Principal principal) {
    googleContactService.uploadGoogleCredentialsJSONFile(file, principal, GOOGLE_CREDENTIALS_DIR_PATH,
        GOOGLE_CONTACT_CREDENTIALS_FILE_PATH);
  }

  @PostMapping("/contact")
  public ResponseEntity<GoogleResponseDto> googleConnection(@RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws Exception {
    String authorizationUrl = googleContactService.authorize(contactGoogleRedirectURI, thirdPartyConfigurationDto);
    GoogleResponseDto googleResponseDto = new GoogleResponseDto();
    googleResponseDto.setHttpLink(authorizationUrl);
    return new ResponseEntity<>(googleResponseDto, HttpStatus.OK);
  }

  @GetMapping(value = "/contact", params = "code")
  public ResponseEntity<String> oauthCallback(@RequestParam(value = "code") String code, Model model) {
    try {
      googleContactService.storeGoogleGeneratedCode(code, contactGoogleRedirectURI);
    } catch (Exception e) {
      return new ResponseEntity<>("Error", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return new ResponseEntity<>("Successfully authorized, please consider closing the window", HttpStatus.OK);
  }

  @GetMapping("/contacts")
  public List<GoogleContact> googleContacts() {
    List<GoogleContact> googleContacts = new ArrayList<>();
    try {
      googleContacts = googleContactService.removeSavedContactsFromGoogleApiContacts();
      return googleContacts;
    } catch (Exception e) {
      return new ArrayList<>();
    }

  }

  @PostMapping("/zoom")
  public ResponseEntity<Map<String, String>> createZoomCredentialsJSONFile(@RequestBody ZoomCredentials zoom) {

    try {
      Map<String, String> response = externalEventServiceFactory
          .getService(EventAPIProvider.ZOOM).createZoomCredentialsJsonFile(
              zoom,
              ZOOM_CREDENTIALS_DIRECTORY_PATH,
              ZOOM_CREDENTIALS_FILE_NAME
          );
      return ResponseEntity.ok(response);
    } catch (IOException e) {
      Map<String, String> response = new HashMap<>();
      response.put("status", "error");
      response.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @PostMapping("/save/zoom/credentials")
  public ResponseEntity<Map<String, String>> saveZoomCredentials(@RequestBody ZoomCredentials zoom) {
    Map<String, String> response = new HashMap<>();

    try {
      externalEventServiceFactory
          .getService(EventAPIProvider.ZOOM).saveZoomCredentials(
              zoom
          );
      response.put("status", "success");
      return ResponseEntity.ok(response);
    } catch (IOException e) {
      response.put("status", "error");
      response.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @PostMapping("/microsoft")
  public ResponseEntity<Map<String, String>> createMicrosoftCredentialsJSONFile(
      @RequestBody MicrosoftCredentials microsoft) {
    try {
      Map<String, String> response = outlookContactService.createMicrosoftCredentialsJsonFile(
          microsoft,
          MICROSOFT_CREDENTIALS_DIRECTORY_PATH,
          MICROSOFT_CREDENTIALS_FILE_NAME
      );
      return ResponseEntity.ok(response);
    } catch (IOException e) {
      Map<String, String> response = new HashMap<>();
      response.put("status", "error");
      response.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @PostMapping("/save/microsoft/credentials")
  public ResponseEntity<Map<String, String>> saveMicrosoftCredentials(
      @RequestBody MicrosoftCredentials microsoft) {
    Map<String, String> response = new HashMap<>();
    try {
      outlookContactService.saveMicrosoftCredentials(
          microsoft
      );
      response.put("status", "success");
      response.put("message", "Microsoft credentials saved successfully.");
      return ResponseEntity.ok(response);
    } catch (IOException e) {
      response.put("status", "error");
      response.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @PostMapping("/generate-link")
  public ResponseEntity<Map<String, String>> generateLinks(
      @RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    Map<String, String> map = new HashMap<>();
    try {
      ExternalEventDto fakeEvent = externalEventServiceFactory.getService(
              EventAPIProvider.fromString(thirdPartyConfigurationDto.getProvider()))
          .createEvent(new ExternalEventDto("2024-07-01T10:00:00", "2024-07-01T11:00:00", thirdPartyConfigurationDto));

      map.put("meetLink", fakeEvent.getOnlineMeetingURL());
      externalEventServiceFactory.getService(EventAPIProvider.fromString(thirdPartyConfigurationDto.getProvider()))
          .deleteEvent(fakeEvent.getThirdPartyId(), thirdPartyConfigurationDto);
      return ResponseEntity.ok(map);
    } catch (IOException e) {

      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(map);
    } catch (GeneralSecurityException e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(map);
    }
  }

  @GetMapping("/google-client-valid")
  public ResponseEntity<Map<String, Boolean>> checkValidGoogleClient() {
    Map<String, Boolean> map = new HashMap<>();
    map.put("validClient", externalEventServiceFactory.getService(EventAPIProvider.GOOGLE).checkValidGoogleClient());
    return ResponseEntity.ok(map);
  }


  @PostMapping("/configuration/calendars")
  public List<CommonCalendar> getCalendarsPerConfiguration(
      @RequestParam("calendarAPIProvider") EventAPIProvider calendarAPIProvider,
      @RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return externalEventServiceFactory.getService(calendarAPIProvider).getCalendarsOptionsPerConfiguration(thirdPartyConfigurationDto);
  }

  @PostMapping(value = "/primary-calendar")
  public ResponseEntity<CommonCalendar> getConfigurationsPrimaryCalendar(@RequestParam(name = "param", required = false) String code,
      @RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto) throws Exception {
    return new ResponseEntity<>(
        externalEventServiceFactory.getService(EventAPIProvider.fromString(thirdPartyConfigurationDto.getProvider()))
            .getConfigurationsPrimaryCalendar(thirdPartyConfigurationDto),
        HttpStatus.OK);
  }

  @PostMapping("/authorize/google")
  public ResponseEntity<GoogleResponseDto> authorizeGoogle(@RequestBody ExternalCalendarDto externalCalendarDto)
      throws Exception {
    String authorizationUrl = externalEventServiceFactory
        .getService(EventAPIProvider.GOOGLE).authorizeGoogle(googleRefreshURI, externalCalendarDto);
    GoogleResponseDto googleResponseDto = new GoogleResponseDto();
    googleResponseDto.setHttpLink(authorizationUrl);
    return new ResponseEntity<>(googleResponseDto, HttpStatus.OK);
  }

  @GetMapping(value = "/authorize/google", params = "code")
  public ResponseEntity<String> authorizeGoogleOauth2Callback(@RequestParam(value = "code") String code, Model model) {
    try {
      externalEventServiceFactory
          .getService(EventAPIProvider.GOOGLE).
          refreshClient(code, googleRefreshURI);
    } catch (Exception e) {
      return new ResponseEntity<>("Error", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return new ResponseEntity<>("Successfully authorized, please consider closing the window", HttpStatus.OK);
  }

  @GetMapping("/check/config/existance")
  public ResponseEntity<Boolean> checkConfigNameExists(@RequestParam String configName) {
    return new ResponseEntity<>(thirdPartyConfigurationRepository.existsByName(configName), HttpStatus.OK);
  }

}
