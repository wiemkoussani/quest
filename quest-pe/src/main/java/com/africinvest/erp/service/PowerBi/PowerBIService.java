package com.africinvest.erp.service.PowerBi;

import com.africinvest.erp.domain.powerBi.*;
import com.africinvest.utils.FileUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

public class PowerBIService {

  private static final Logger logger = LoggerFactory.getLogger(PowerBIService.class);

  private static String TENANT_ID;
  private static String CLIENT_SECRET;
  private static String CLIENT_ID;
  private static String REPORT_ID;
  private static String WORKSPACE_ID;

  private PowerBIService() {
    throw new IllegalStateException("Power BI service class");
  }

  public static EmbedConfig getEmbedConfig(String accessToken, String path,
      String... additionalDatasetIds) throws JsonProcessingException {
    loadCredentialsFromFile(path);
    if (REPORT_ID == null || REPORT_ID.isEmpty()) {
      throw new RuntimeException("Empty Report Id");
    }
    if (WORKSPACE_ID == null || WORKSPACE_ID.isEmpty()) {
      throw new RuntimeException("Empty Workspace Id");
    }

    StringBuilder urlStringBuilder = new StringBuilder(
        "https://api.powerbi.com/v1.0/myorg/groups/");
    urlStringBuilder.append(WORKSPACE_ID);
    urlStringBuilder.append("/reports/");
    urlStringBuilder.append(REPORT_ID);
    HttpHeaders reqHeader = new HttpHeaders();
    reqHeader.put("Content-Type", Arrays.asList("application/json"));
    reqHeader.put("Authorization", Arrays.asList("Bearer " + accessToken));
    HttpEntity<String> reqEntity = new HttpEntity<>(reqHeader);
    String endPointUrl = urlStringBuilder.toString();
    RestTemplate getReportRestTemplate = new RestTemplate();
    ResponseEntity<String> response = getReportRestTemplate.exchange(endPointUrl, HttpMethod.GET,
        reqEntity, String.class);
    HttpHeaders responseHeader = response.getHeaders();
    String responseBody = response.getBody();
    EmbedConfig reportEmbedConfig = new EmbedConfig();
    ObjectMapper mapper = new ObjectMapper();
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    ReportConfig embedReport = mapper.readValue(responseBody, ReportConfig.class);
    reportEmbedConfig.embedReports = new ArrayList<ReportConfig>();
    reportEmbedConfig.embedReports.add(embedReport);
    JSONObject responseObj = new JSONObject(responseBody);
    List<String> datasetIds = new ArrayList<String>();
    datasetIds.add(responseObj.getString("datasetId"));
    for (String datasetId : additionalDatasetIds) {
      datasetIds.add(datasetId);
      System.out.println(datasetId);
    }
    reportEmbedConfig.embedToken = PowerBIService.getEmbedToken(accessToken, REPORT_ID, datasetIds);
    return reportEmbedConfig;
  }

  public static EmbedToken getEmbedToken(String accessToken, String reportId,
      List<String> datasetIds, String... targetWorkspaceIds)
      throws JsonProcessingException {
    final String TOKEN_URI = "https://api.powerbi.com/v1.0/myorg/GenerateToken";
    RestTemplate restTemplate = new RestTemplate();
    HttpHeaders headers = new HttpHeaders();
    headers.put("Content-Type", Arrays.asList("application/json"));
    headers.put("Authorization", Arrays.asList("Bearer " + accessToken));
    JSONArray jsonDatasets = new JSONArray();
    for (String datasetId : datasetIds) {
      jsonDatasets.put(new JSONObject().put("id", datasetId));
    }
    JSONArray jsonReports = new JSONArray();
    jsonReports.put(new JSONObject().put("id", reportId));
    JSONArray jsonWorkspaces = new JSONArray();
    for (String targetWorkspaceId : targetWorkspaceIds) {
      jsonWorkspaces.put(new JSONObject().put("id", targetWorkspaceId));
    }
    JSONObject requestBody = new JSONObject();
    requestBody.put("datasets", jsonDatasets);
    requestBody.put("reports", jsonReports);
    requestBody.put("targetWorkspaces", jsonWorkspaces);
    HttpEntity<String> httpEntity = new HttpEntity<>(requestBody.toString(), headers);
    ResponseEntity<String> response = restTemplate.postForEntity(TOKEN_URI, httpEntity, String.class);
    HttpHeaders responseHeader = response.getHeaders();
    String responseBody = response.getBody();
    ObjectMapper mapper = new ObjectMapper();
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    EmbedToken embedToken = mapper.readValue(responseBody, EmbedToken.class);

    return embedToken;
  }

  public static Map<String, String> createMicrosoftCredentialsJsonFile(PowerBiCredentials powerBiCredentials,
      String powerBiCredentialsDirectoryPath,
      String powerBiCredentialsFileName) throws IOException {

    Map<String, String> response = new HashMap<>();
    ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writeValueAsString(powerBiCredentials);

    Path directory = Path.of(powerBiCredentialsDirectoryPath);
    if (!Files.exists(directory)) {
      Files.createDirectories(directory);
    }

    File file = new File(powerBiCredentialsDirectoryPath, powerBiCredentialsFileName);
    try (FileWriter writer = new FileWriter(file)) {
      writer.write(json);
    }

    response.put("status", "success");
    return response;

  }


  public static IframeConfig getIframeConfig(String directoryPath, String fileName) throws IOException {
    Path filePath = Path.of(directoryPath, fileName);
    if (!Files.exists(filePath)) {
      return new IframeConfig();
    }
    return FileUtils.readJsonFile(filePath.toString(), IframeConfig.class);
  }

  public static EmbedTokenResponse getEmbedTokenForUser(String accessToken, String path,
      String userLogin, boolean useRls) throws JsonProcessingException {
    logger.info("[PowerBI] Loading credentials from path: '{}'", path);
    loadCredentialsFromFile(path);
    logger.info("[PowerBI] Loaded WORKSPACE_ID: '{}'", WORKSPACE_ID);
    logger.info("[PowerBI] Loaded REPORT_ID: '{}'", REPORT_ID);

    RestTemplate restTemplate = new RestTemplate();
    HttpHeaders headers = new HttpHeaders();
    headers.put("Content-Type", Arrays.asList("application/json"));
    headers.put("Authorization", Arrays.asList("Bearer " + accessToken));

    String reportInfoUrl = "https://api.powerbi.com/v1.0/myorg/groups/" + WORKSPACE_ID + "/reports/" + REPORT_ID;
    HttpEntity<String> reqEntity = new HttpEntity<>(headers);
    ResponseEntity<String> reportResponse = restTemplate.exchange(reportInfoUrl, HttpMethod.GET, reqEntity, String.class);
    JSONObject reportObj = new JSONObject(reportResponse.getBody());
    String embedUrl = reportObj.getString("embedUrl");
    String datasetId = reportObj.getString("datasetId");

    JSONArray jsonDatasets = new JSONArray();
    jsonDatasets.put(new JSONObject().put("id", datasetId));
    JSONArray jsonReports = new JSONArray();
    jsonReports.put(new JSONObject().put("id", REPORT_ID));
    JSONArray jsonWorkspaces = new JSONArray();
    jsonWorkspaces.put(new JSONObject().put("id", WORKSPACE_ID));

    JSONObject requestBody = new JSONObject();
    requestBody.put("datasets", jsonDatasets);
    requestBody.put("reports", jsonReports);
    requestBody.put("targetWorkspaces", jsonWorkspaces);

    if (useRls && (userLogin == null || userLogin.isEmpty())) {
      throw new IllegalStateException(
          "[PowerBI] RLS requested but userLogin is null or empty — cannot generate RLS token");
    }

    if (useRls) {
      JSONObject identity = new JSONObject();
      identity.put("username", userLogin);
      identity.put("roles", new JSONArray().put("LoggedUser"));
      identity.put("datasets", new JSONArray().put(datasetId));
      requestBody.put("identities", new JSONArray().put(identity));
      logger.info("[PowerBI] RLS identity — username: '{}', roles: {}, datasetId: '{}'",
          userLogin, Arrays.asList("LoggedUser"), datasetId);
    }

    logger.info("[PowerBI] Using workspaceId: {}", WORKSPACE_ID);
    logger.info("[PowerBI] Using reportId: {}", REPORT_ID);
    logger.info("[PowerBI] Using datasetId: {}", datasetId);
    String generateTokenUrl = "https://api.powerbi.com/v1.0/myorg/groups/" + WORKSPACE_ID + "/reports/" + REPORT_ID + "/GenerateToken";
    logger.info("[PowerBI] GenerateToken URL: {}", generateTokenUrl);
    logger.info("[PowerBI] Request body: {}", requestBody);

    HttpEntity<String> tokenRequest = new HttpEntity<>(requestBody.toString(), headers);
    ResponseEntity<String> tokenResponse = restTemplate.postForEntity(
        generateTokenUrl, tokenRequest, String.class);

    ObjectMapper mapper = new ObjectMapper();
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    EmbedToken embedToken = mapper.readValue(tokenResponse.getBody(), EmbedToken.class);

    return new EmbedTokenResponse(embedToken.token, embedUrl, REPORT_ID, embedToken.expiration);
  }

  public static void saveIframeConfig(IframeConfig iframeConfig, String directoryPath, String fileName) throws IOException {
    Path directory = Path.of(directoryPath);
    if (!Files.exists(directory)) {
      Files.createDirectories(directory);
    }
    ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writeValueAsString(iframeConfig);
    File file = new File(directoryPath, fileName);
    try (FileWriter writer = new FileWriter(file)) {
      writer.write(json);
    }
  }

  private static void loadCredentialsFromFile(String credentialsFilePath) {
    Optional<PowerBiCredentials> optionalCredentials = readCredentialsFromFile(
        credentialsFilePath);

    if (optionalCredentials.isPresent()) {
      PowerBiCredentials credentials = optionalCredentials.get();
      TENANT_ID = credentials.getTenantId();
      CLIENT_ID = credentials.getClientId();
      CLIENT_SECRET = credentials.getSecret();
      WORKSPACE_ID = credentials.getWorkspaceId();
      REPORT_ID = credentials.getReportId();

    } else {
      throw new RuntimeException("Microsoft Credentials not found!");
    }
  }

  public static Optional<PowerBiCredentials> getSdkConfig(String directoryPath, String fileName) {
    return readCredentialsFromFile(directoryPath + fileName);
  }

  private static Optional<PowerBiCredentials> readCredentialsFromFile(String filePath) {
    if (Files.exists(Path.of(filePath))) {
      try {
        return Optional.of(FileUtils.readJsonFile(filePath, PowerBiCredentials.class));
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
    return Optional.empty();
  }
}