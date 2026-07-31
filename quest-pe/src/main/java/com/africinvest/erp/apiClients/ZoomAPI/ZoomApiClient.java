package com.africinvest.erp.apiClients.ZoomAPI;

import com.africinvest.erp.dto.apiConfiguration.ZoomCredentials;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.utils.FileUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class ZoomApiClient {

  private final RestTemplate restTemplate;
  private final String ZOOM_BASE_URL;
  private final String OAUTH_API_URL;
  private final String CREDENTIALS_DIRECTORY_PATH;
  private final String CREDENTIALS_FILENAME;

  private String ACCOUNT_ID;
  private String CLIENT_ID;
  private String CLIENT_SECRET;
  private String accessToken;
  private LocalDateTime accessTokenExpiry;

  public ZoomApiClient(
      RestTemplate restTemplate,
      @Value("${zoom.api.baseUrl:#{null}}") String zoomApiBaseUrl,
      @Value("${zoom.credentials.directory.path:#{null}}") String credentialsDirPath,
      @Value("${zoom.credentials.filename:#{null}}") String credentialsFilename,
      @Value("${zoom.api.oauth-api-url:#{null}}") String oauthApiURL) {
    this.restTemplate = restTemplate;
    this.ZOOM_BASE_URL = zoomApiBaseUrl;
    this.OAUTH_API_URL = oauthApiURL;
    this.CREDENTIALS_DIRECTORY_PATH = credentialsDirPath;
    this.CREDENTIALS_FILENAME = credentialsFilename;
  }

  public ZoomMeeting createMeeting(ZoomMeeting zoomMeeting) {

    HttpHeaders headers = createHeaders();
    HttpEntity<ZoomMeeting> requestEntity = new HttpEntity<>(zoomMeeting, headers);
    String createMeetingUrl = ZOOM_BASE_URL + "/users/me/meetings";

    ResponseEntity<ZoomMeeting> responseEntity = restTemplate
        .exchange(
            createMeetingUrl,
            HttpMethod.POST,
            requestEntity,
            ZoomMeeting.class
        );

    if (responseEntity.getStatusCode().is2xxSuccessful()) {
      return responseEntity.getBody();
    } else {
      throw new RuntimeException(
          "Failed to create Zoom meeting. Status code: " + responseEntity.getStatusCodeValue()
      );
    }
  }

  public ZoomMeeting createMeetingByConfig(ZoomMeeting zoomMeeting, ThirdPartyConfigurationDto thirdPartyConfigurationDto) {

    HttpHeaders headers = createHeadersByConfig(thirdPartyConfigurationDto);
    HttpEntity<ZoomMeeting> requestEntity = new HttpEntity<>(zoomMeeting, headers);
    String createMeetingUrl = ZOOM_BASE_URL + "/users/me/meetings";

    ResponseEntity<ZoomMeeting> responseEntity = restTemplate
        .exchange(
            createMeetingUrl,
            HttpMethod.POST,
            requestEntity,
            ZoomMeeting.class
        );

    if (responseEntity.getStatusCode().is2xxSuccessful()) {
      return responseEntity.getBody();
    } else {
      throw new RuntimeException(
          "Failed to create Zoom meeting. Status code: " + responseEntity.getStatusCodeValue()
      );
    }
  }

  public void updateMeeting(ZoomMeeting zoomMeeting) {
    String url = ZOOM_BASE_URL + "/meetings/" + zoomMeeting.getId();
    HttpHeaders headers = createHeaders();
    HttpEntity<ZoomMeeting> requestEntity = new HttpEntity<>(zoomMeeting, headers);

    ResponseEntity<ZoomMeeting> responseEntity = restTemplate.exchange(
        url,
        HttpMethod.PATCH,
        requestEntity,
        ZoomMeeting.class
    );

    if (responseEntity.getStatusCode().isError()) {
      throw new RuntimeException(
          "Failed to update Zoom meeting. Status code: " + responseEntity.getStatusCodeValue()
      );
    }
  }


  public void deleteMeeting(String meetingId) {
    HttpHeaders headers = createHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("Authorization", "Bearer " + accessToken);

    String url = ZOOM_BASE_URL + "/meetings/" + meetingId;
    HttpEntity<?> entity = new HttpEntity<>(headers);
    ResponseEntity<String> response = restTemplate
        .exchange(
            url,
            HttpMethod.DELETE,
            entity,
            String.class
        );

    if (response.getStatusCode().isError()) {
      throw new RuntimeException(
          "Failed to cancel Zoom meeting of id: "
              + meetingId
              + ". Status code: "
              + response.getStatusCodeValue()
      );
    }
  }

  private HttpHeaders createHeaders() {
    if (accessTokenExpiry == null ||
        !StringUtils.hasText(accessToken) ||
        LocalDateTime.now().isAfter(accessTokenExpiry)) {
      generateAccessToken();
    }

    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + accessToken);
    headers.set("Content-Type", MediaType.APPLICATION_JSON_VALUE);

    return headers;
  }

  private HttpHeaders createHeadersByConfig(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    this.generateAccessTokenByConfig(thirdPartyConfigurationDto);
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + accessToken);
    headers.set("Content-Type", MediaType.APPLICATION_JSON_VALUE);

    return headers;
  }


  private void loadCredentialsFromFile(String credentialsFilePath) throws IOException {
    Optional<ZoomCredentials> optionalCredentials = readCredentialsFromFile(credentialsFilePath);
    if (optionalCredentials.isPresent()) {
      ZoomCredentials credentials = optionalCredentials.get();
      this.ACCOUNT_ID = credentials.getAccountId();
      this.CLIENT_ID = credentials.getClientId();
      this.CLIENT_SECRET = credentials.getClientSecret();
    } else {
      throw new RuntimeException("Zoom Credentials not found!");
    }
  }

  private Optional<ZoomCredentials> readCredentialsFromFile(String filePath) throws IOException {
    if (Files.exists(Path.of(filePath))) {
      return Optional.of(FileUtils.readJsonFile(filePath, ZoomCredentials.class));
    }
    return Optional.empty();
  }

  private void generateAccessToken() {

    try {
      loadCredentialsFromFile(CREDENTIALS_DIRECTORY_PATH + CREDENTIALS_FILENAME);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    URI uri = UriComponentsBuilder
        .fromUriString(OAUTH_API_URL)
        .queryParam("grant_type", "account_credentials")
        .queryParam("account_id", ACCOUNT_ID)
        .build()
        .toUri();

    HttpHeaders headers = new HttpHeaders();
    headers.setBasicAuth(CLIENT_ID, CLIENT_SECRET);
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    HttpEntity<?> requestEntity = new HttpEntity<>(headers);

    ResponseEntity<AccessTokenResponse> responseEntity = restTemplate
        .exchange(
            uri,
            HttpMethod.POST,
            requestEntity,
            AccessTokenResponse.class
        );

    if (responseEntity.getStatusCode() == HttpStatus.OK) {
      AccessTokenResponse accessTokenResponse = responseEntity.getBody();
      if (accessTokenResponse != null) {
        this.accessToken = accessTokenResponse.getAccessToken();
        this.accessTokenExpiry = LocalDateTime
            .now()
            .plusSeconds(accessTokenResponse.getExpiresIn());
      }
    }
  }

  private void generateAccessTokenByConfig(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {

    Map<String, String> credentialsMap = this.getCredentialsData(thirdPartyConfigurationDto.getConfiguration());
    String accountId = credentialsMap.getOrDefault("accountId", "");
    String clientId = credentialsMap.getOrDefault("clientId", "");
    String clientSecret = credentialsMap.getOrDefault("clientSecret", "");

    URI uri = UriComponentsBuilder
        .fromUriString(OAUTH_API_URL)
        .queryParam("grant_type", "account_credentials")
        .queryParam("account_id", accountId)
        .build()
        .toUri();

    HttpHeaders headers = new HttpHeaders();
    headers.setBasicAuth(clientId, clientSecret);
    headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
    HttpEntity<?> requestEntity = new HttpEntity<>(headers);

    ResponseEntity<AccessTokenResponse> responseEntity = restTemplate
        .exchange(
            uri,
            HttpMethod.POST,
            requestEntity,
            AccessTokenResponse.class
        );

    if (responseEntity.getStatusCode() == HttpStatus.OK) {
      AccessTokenResponse accessTokenResponse = responseEntity.getBody();
      if (accessTokenResponse != null) {
        this.accessToken = accessTokenResponse.getAccessToken();
        this.accessTokenExpiry = LocalDateTime
            .now()
            .plusSeconds(accessTokenResponse.getExpiresIn());
      }
    }
  }

  private Map<String, String> getCredentialsData(String credentialsData) {

    Map<String, String> clientData = new HashMap<>();

    Gson gson = new Gson();
    JsonObject jsonObject = gson.fromJson(credentialsData, JsonObject.class);

    String accountId = jsonObject.get("accountId").getAsString();
    String clientId = jsonObject.get("clientId").getAsString();
    String clientSecret = jsonObject.get("clientSecret").getAsString();
    clientData.put("accountId", accountId);
    clientData.put("clientId", clientId);
    clientData.put("clientSecret", clientSecret);
    return clientData;
  }

  @Getter
  private static class AccessTokenResponse {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("expires_in")
    private int expiresIn;
  }
}