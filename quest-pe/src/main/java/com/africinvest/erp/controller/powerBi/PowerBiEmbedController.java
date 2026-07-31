package com.africinvest.erp.controller.powerBi;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.powerBi.EmbedConfig;
import com.africinvest.erp.domain.powerBi.EmbedTokenResponse;
import com.africinvest.erp.domain.powerBi.IframeConfig;
import com.africinvest.erp.domain.powerBi.PowerBiCredentials;
import com.africinvest.erp.service.PowerBi.AzureADService;
import com.africinvest.erp.service.PowerBi.PowerBIService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequiredArgsConstructor
@RequestMapping("/erp/powerBi")
public class PowerBiEmbedController {

  static final Logger logger = LoggerFactory.getLogger(PowerBiEmbedController.class);

  private final AzureADService azureADService;
  private final SessionBean sessionBean;

  @Value("${powerbi.credentials.directory.path:#{null}}")
  private String POWER_BI_CREDENTIALS_DIRECTORY_PATH;
  @Value("${powerbi.credentials.filename:#{null}}")
  private String POWER_BI_CREDENTIALS_FILE_NAME;
  @Value("${powerbi.iframe.filename:powerbi-iframe.json}")
  private String POWER_BI_IFRAME_FILE_NAME;

  @Value("${powerbi.rls.enforced:false}")
  private boolean rlsEnforced;

  @GetMapping()
  public ModelAndView embedReportHome() {
    return new ModelAndView("EmbedReport");
  }

  @GetMapping(path = "/getembedinfo")
  @ResponseBody
  public ResponseEntity<String> embedInfoController() throws JsonProcessingException {
    if (rlsEnforced) {
      logger.warn("[PowerBI] getembedinfo (non-RLS) blocked — RLS is enforced (powerbi.rls.enforced=true)");
      return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
          .body("RLS is enforced — the non-RLS embed endpoint is disabled.");
    }
    String accessToken;
    try {
      accessToken = azureADService.getAccessToken();
    } catch (ExecutionException | MalformedURLException | RuntimeException ex) {
      logger.error(ex.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    } catch (InterruptedException interruptedEx) {
      logger.error(interruptedEx.getMessage());
      Thread.currentThread().interrupt();
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(interruptedEx.getMessage());
    }
    try {
      EmbedConfig reportEmbedConfig = PowerBIService.getEmbedConfig(accessToken,
          POWER_BI_CREDENTIALS_DIRECTORY_PATH + POWER_BI_CREDENTIALS_FILE_NAME);
      JSONArray jsonArray = new JSONArray();
      for (int i = 0; i < reportEmbedConfig.embedReports.size(); i++) {
        jsonArray.put(reportEmbedConfig.embedReports.get(i).getJSONObject());
      }
      JSONObject responseObj = new JSONObject();
      responseObj.put("embedToken", reportEmbedConfig.embedToken.token);
      responseObj.put("embedReports", jsonArray);
      responseObj.put("tokenExpiry", reportEmbedConfig.embedToken.expiration);
      return ResponseEntity.ok(responseObj.toString());
    } catch (HttpClientErrorException hcex) {
      StringBuilder errMsgStringBuilder = new StringBuilder("Error: ");
      errMsgStringBuilder.append(hcex.getMessage());
      HttpHeaders header = hcex.getResponseHeaders();
      List<String> requestIds = header.get("requestId");
      if (requestIds != null) {
        for (String requestId : requestIds) {
          errMsgStringBuilder.append("\nRequest Id: ").append(requestId);
        }
      }
      String errMsg = errMsgStringBuilder.toString();
      logger.error(errMsg);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errMsg);
    } catch (RuntimeException rex) {
      logger.error(rex.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(rex.getMessage());
    }
  }

  @GetMapping("/embed-token")
  @ResponseBody
  public ResponseEntity<?> getEmbedToken(
      @RequestParam(value = "rls", defaultValue = "false") boolean useRls) {

    if (rlsEnforced) {
      useRls = true;
    }

    String userLogin = null;
    if (useRls && sessionBean.getUser() != null) {
      userLogin = sessionBean.getUser().getLogin();
    }

    // No RLS identity => no access. Deny before any token is generated.
    if (useRls && (userLogin == null || userLogin.isEmpty())) {
      logger.warn("[PowerBI] RLS required but no authenticated user login available — denying embed token");
      return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
          .body("RLS is enforced but no user identity is available — access denied.");
    }

    // Approach 1: Service Principal (app-only). Power BI accepts the RLS "identities" array
    try {
      String accessToken = azureADService.getAccessToken();
      EmbedTokenResponse response = PowerBIService.getEmbedTokenForUser(
          accessToken,
          POWER_BI_CREDENTIALS_DIRECTORY_PATH + POWER_BI_CREDENTIALS_FILE_NAME,
          userLogin,
          useRls
      );
      return ResponseEntity.ok(response);
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      logger.warn("[PowerBI] Service Principal RLS embed token failed (interrupted), falling back to Master User: {}", ex.getMessage());
    } catch (ExecutionException | MalformedURLException | JsonProcessingException | RuntimeException ex) {
      logger.warn("[PowerBI] Service Principal RLS embed token failed, falling back to Master User: {}", ex.getMessage());
    }

    // Approach 2: Master User (ROPC) fallback.
    String accessToken;
    try {
      accessToken = azureADService.getMasterUserAccessToken();
    } catch (ExecutionException | MalformedURLException | RuntimeException ex) {
      logger.error("[PowerBI] Master User RLS embed token also failed: {}", ex.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      logger.error("[PowerBI] Master User RLS embed token also failed: {}", ex.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }

    try {
      EmbedTokenResponse response = PowerBIService.getEmbedTokenForUser(
          accessToken,
          POWER_BI_CREDENTIALS_DIRECTORY_PATH + POWER_BI_CREDENTIALS_FILE_NAME,
          userLogin,
          useRls
      );
      return ResponseEntity.ok(response);
    } catch (JsonProcessingException ex) {
      logger.error("[PowerBI] Master User RLS embed token also failed: {}", ex.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
  }

  @GetMapping("/iframe-url")
  @ResponseBody
  public ResponseEntity<IframeConfig> getIframeUrl() {
    if (rlsEnforced) {
      logger.warn("[PowerBI] iframe-url (non-RLS) blocked — RLS is enforced (powerbi.rls.enforced=true)");
      return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
    }
    try {
      IframeConfig config = PowerBIService.getIframeConfig(
          POWER_BI_CREDENTIALS_DIRECTORY_PATH,
          POWER_BI_IFRAME_FILE_NAME
      );
      return ResponseEntity.ok(config);
    } catch (IOException e) {
      logger.error(e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @PostMapping("/iframe-url")
  @ResponseBody
  public ResponseEntity<Map<String, String>> saveIframeUrl(@RequestBody IframeConfig iframeConfig) {
    try {
      PowerBIService.saveIframeConfig(
          iframeConfig,
          POWER_BI_CREDENTIALS_DIRECTORY_PATH,
          POWER_BI_IFRAME_FILE_NAME
      );
      Map<String, String> response = new HashMap<>();
      response.put("status", "success");
      return ResponseEntity.ok(response);
    } catch (IOException e) {
      logger.error(e.getMessage());
      Map<String, String> response = new HashMap<>();
      response.put("status", "error");
      response.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @GetMapping("/config")
  @ResponseBody
  public ResponseEntity<Map<String, Object>> getSdkConfig() {
    try {
      Optional<PowerBiCredentials> creds = PowerBIService.getSdkConfig(
          POWER_BI_CREDENTIALS_DIRECTORY_PATH, POWER_BI_CREDENTIALS_FILE_NAME);
      if (creds.isEmpty()) {
        return ResponseEntity.notFound().build();
      }
      PowerBiCredentials c = creds.get();
      Map<String, Object> result = new HashMap<>();
      result.put("tenantId", c.getTenantId());
      result.put("clientId", c.getClientId());
      result.put("workspaceId", c.getWorkspaceId());
      result.put("reportId", c.getReportId());
      return ResponseEntity.ok(result);
    } catch (Exception e) {
      logger.error(e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @PostMapping("/config")
  @ResponseBody
  public ResponseEntity<Map<String, String>> createMicrosoftCredentialsJSONFile(
      @RequestBody PowerBiCredentials powerBiCredentials) {
    try {
      Map<String, String> response = PowerBIService.createMicrosoftCredentialsJsonFile(
          powerBiCredentials,
          POWER_BI_CREDENTIALS_DIRECTORY_PATH,
          POWER_BI_CREDENTIALS_FILE_NAME
      );
      return ResponseEntity.ok(response);
    } catch (IOException e) {
      Map<String, String> response = new HashMap<>();
      response.put("status", "error");
      response.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }
}