package com.africinvest.erp.service.PowerBi;

import com.africinvest.erp.config.propertiesConfig.PowerBiConfig;
import com.africinvest.erp.domain.powerBi.PowerBiCredentials;
import com.africinvest.utils.FileUtils;
import com.microsoft.aad.msal4j.ClientCredentialFactory;
import com.microsoft.aad.msal4j.ClientCredentialParameters;
import com.microsoft.aad.msal4j.ConfidentialClientApplication;
import com.microsoft.aad.msal4j.PublicClientApplication;
import com.microsoft.aad.msal4j.UserNamePasswordParameters;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AzureADService {

  static final Logger logger = LoggerFactory.getLogger(AzureADService.class);

  private final PowerBiConfig config;

  private static final String SCOPE = "https://analysis.windows.net/powerbi/api/.default";
  private static final String AUTHORITY_BASE = "https://login.microsoftonline.com/";

  private static String TENANT_ID;
  private static String CLIENT_ID;
  private static String CLIENT_SECRET;

  @Value("${powerbi.credentials.directory.path:#{null}}")
  private String POWER_BI_CREDENTIALS_DIRECTORY_PATH;

  @Value("${powerbi.credentials.filename:#{null}}")
  private String POWER_BI_CREDENTIALS_FILE_NAME;

  /**
   * Service Principal (app-only) flow. Used for the plain, non-RLS embed.
   */
  public String getAccessToken() throws MalformedURLException, InterruptedException, ExecutionException {
    loadCredentialsFromFile(POWER_BI_CREDENTIALS_DIRECTORY_PATH + POWER_BI_CREDENTIALS_FILE_NAME);

    ConfidentialClientApplication app = ConfidentialClientApplication
        .builder(CLIENT_ID, ClientCredentialFactory.createFromSecret(CLIENT_SECRET))
        .authority(AUTHORITY_BASE + TENANT_ID)
        .build();

    ClientCredentialParameters params = ClientCredentialParameters
        .builder(Collections.singleton(SCOPE))
        .build();

    return app.acquireToken(params).get().accessToken();
  }

  /**
   * Master User (ROPC) flow. Used for the RLS embed, since identities require a delegated user context.
   */
  public String getMasterUserAccessToken() throws MalformedURLException, InterruptedException, ExecutionException {
    loadCredentialsFromFile(POWER_BI_CREDENTIALS_DIRECTORY_PATH + POWER_BI_CREDENTIALS_FILE_NAME);

    PublicClientApplication app = PublicClientApplication
        .builder(CLIENT_ID)
        .authority(AUTHORITY_BASE + TENANT_ID)
        .build();

    UserNamePasswordParameters params = UserNamePasswordParameters
        .builder(
            Set.of(SCOPE),
            config.getMasterUsername(),
            config.getMasterPassword().toCharArray()
        )
        .build();

    return app.acquireToken(params).get().accessToken();
  }

  private static void loadCredentialsFromFile(String credentialsFilePath) {
    Optional<PowerBiCredentials> optionalCredentials = readCredentialsFromFile(credentialsFilePath);
    if (optionalCredentials.isPresent()) {
      PowerBiCredentials credentials = optionalCredentials.get();
      TENANT_ID = credentials.getTenantId();
      CLIENT_ID = credentials.getClientId();
      CLIENT_SECRET = credentials.getSecret();
    } else {
      throw new RuntimeException("Power BI Credentials not found!");
    }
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