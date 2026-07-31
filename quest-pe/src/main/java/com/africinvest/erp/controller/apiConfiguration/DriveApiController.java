package com.africinvest.erp.controller.apiConfiguration;


import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.controller.calendar.GoogleResponseDto;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.externalDrive.CommonFileMapper;
import com.africinvest.erp.converters.mappers.externalEvent.ThirdPartyExternalEventMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.thirdParty.CommonFileDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.utils.FileUtils;
import com.google.api.client.auth.oauth2.AuthorizationCodeRequestUrl;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.*;
import java.security.GeneralSecurityException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/api-drive")
@CrossOrigin("*")
@RequiredArgsConstructor
public class DriveApiController {

  private static HttpTransport httpTransport;
  private static com.google.api.services.drive.Drive client;
  private static final String APPLICATION_NAME = "Google Drive";
  private static final int KILOBYTE = 1024;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
  private final ThirdPartyExternalEventMapper thirdPartyExternalEventMapper;
  private final CommonFileMapper commonFileMapper;
  private final AIUserRepository aiUserRepository;
  private final SessionBean sessionBean;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private GoogleAuthorizationCodeFlow flow;
  private Credential credential;
  private GoogleClientSecrets clientSecrets;
  @Value("${application.fileUploadPath:#{null}}")
  private String uploadPath;
  @Value("${drive.api.googleRefreshURI:#{null}}")
  private String googleDriveRedirectURI;
  private String authCode;

  @PostMapping("/authorize/google/drive")
  public ResponseEntity<GoogleResponseDto> authorizeGoogle(@RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws Exception {
    String authorizationUrl = this.authorizeGoogle(googleDriveRedirectURI, thirdPartyConfigurationDto);
    GoogleResponseDto googleResponseDto = new GoogleResponseDto();
    googleResponseDto.setHttpLink(authorizationUrl);
    return new ResponseEntity<>(googleResponseDto, HttpStatus.OK);
  }

  @GetMapping(value = "/authorize/google/drive", params = "code")
  public ResponseEntity<String> authorizeGoogleOauth2Callback(@RequestParam(value = "code") String code) {
    try {
      this.storeGoogleGeneratedCode(code);
    } catch (Exception e) {
      return new ResponseEntity<>("Error", HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return new ResponseEntity<>("Successfully authorized, please consider closing the window", HttpStatus.OK);
  }

  public void storeGoogleGeneratedCode(String code) throws IOException {
    this.authCode = code;
  }

  @PostMapping("/configuration/documents")
  public List<CommonFileDto> getDocumentsPerConfiguration() {
    return getDocumentsOptionsPerConfiguration();
  }

  public List<CommonFileDto> getDocumentsOptionsPerConfiguration() {
    try {
      return this.getDocumentsList(this.authCode, this.googleDriveRedirectURI);
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  @PostMapping("/download")
  public List<DocumentDto> downloadDocumentsFromDrive(@RequestBody List<String> selectFilesToDownload) {
    List<DocumentDto> uploadedDocumentsDtos = new ArrayList<>();
    List<Document> uploadedDocuments = new ArrayList<>();
    try {
      for (String docId : selectFilesToDownload) {
        OutputStream outputStream = new ByteArrayOutputStream();
        File fileMetadata = client.files().get(docId).setFields("mimeType, name").execute();
        String mimeType = fileMetadata.getMimeType();
        String originalName = fileMetadata.getName();
        String fileName = FileUtils.generateUniqueFileName();
        String exportMimeType = getExportMimeType(mimeType);

        if (isGoogleWorkspaceFile(mimeType)) {
          // Export Google Workspace file
          if (exportMimeType != null) {
            client.files().export(docId, exportMimeType).executeMediaAndDownloadTo(outputStream);
            fileName = addFileExtensionBasedOnMimeType(fileName, exportMimeType);

          } else {
            System.err.println("Unsupported Google Workspace file type: " + mimeType);
            continue;
          }
        } else if (isBinaryFile(mimeType)) {
          // Download binary file directly
          client.files().get(docId).executeMediaAndDownloadTo(outputStream);
        } else {
          System.err.println("Unsupported file type: " + mimeType);
          continue;
        }
        byte[] bytes = saveOutputStreamToFile(outputStream, uploadPath, fileName);
        Document doc = this.processUploadedDocument(fileName, originalName, uploadPath, exportMimeType, bytes);
        uploadedDocuments.add(doc);
      }
    } catch (GoogleJsonResponseException e) {

      logger.error("An error occurred", e);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentMapper.documentListToDocumentDtoList(uploadedDocuments);
  }

  private String addFileExtensionBasedOnMimeType(String fileName, String mimeType) {
    String extension = this.getExtension(mimeType);
    if (extension != null && !fileName.endsWith(extension)) {
      fileName = fileName + extension;
    }
    return fileName;
  }

  private String getExtension(String mimeType) {
    Map<String, String> mimeToExtension = new HashMap<>();
    mimeToExtension.put("application/vnd.openxmlformats-officedocument.wordprocessingml.document", ".docx");  // DOCX for Google Docs
    mimeToExtension.put("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", ".xlsx");  // XLSX for Google Sheets
    mimeToExtension.put("application/vnd.openxmlformats-officedocument.presentationml.presentation", ".pptx");  // PPTX for Google Slides
    mimeToExtension.put("application/pdf", ".pdf");  // PDF format
    mimeToExtension.put("application/vnd.oasis.opendocument.spreadsheet", ".ods");
    String extension = mimeToExtension.get(mimeType);
    return extension;
  }

  private boolean isGoogleWorkspaceFile(String mimeType) {
    return mimeType.startsWith("application/vnd.google-apps.");
  }

  private String getExportMimeType(String mimeType) {
    switch (mimeType) {
      case "application/vnd.google-apps.document": // Google Docs
        return "application/vnd.openxmlformats-officedocument.wordprocessingml.document"; // DOCX
      case "application/vnd.google-apps.spreadsheet": // Google Sheets
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"; // XLSX
      case "application/vnd.google-apps.presentation": // Google Slides
        return "application/vnd.openxmlformats-officedocument.presentationml.presentation"; // PPTX
      case "application/vnd.google-apps.drawing": // Google Drawings
        return "image/png"; // PNG
      default:
        return null;
    }
  }

  private boolean isBinaryFile(String mimeType) {
    // binary file MIME types
    return mimeType.startsWith("application/pdf") || // PDFs
        mimeType.startsWith("application/msword") || // Word documents
        mimeType.startsWith("application/vnd.openxmlformats-officedocument.") || // Modern Office files
        mimeType.startsWith("image/") || // Images
        mimeType.startsWith("video/") || // Videos
        mimeType.startsWith("audio/") ||
        mimeType.startsWith("application/vnd.oasis.opendocument.spreadsheet");   // Audio files
  }

  private byte[] saveOutputStreamToFile(OutputStream outputStream, String directoryPath, String fileName) throws IOException {
    java.io.File directory = new java.io.File(directoryPath);
    if (!directory.exists()) {
      if (!directory.mkdirs()) {
        throw new IOException("Failed to create directory: " + directoryPath);
      }
    }

    InputStream inputStream = new ByteArrayInputStream(((ByteArrayOutputStream) outputStream).toByteArray());

    java.io.File outputFile = new java.io.File(directory, fileName);
    try (FileOutputStream fileOutputStream = new FileOutputStream(outputFile)) {
      byte[] buffer = new byte[KILOBYTE];
      int bytesRead;
      while ((bytesRead = inputStream.read(buffer)) != -1) {
        fileOutputStream.write(buffer, 0, bytesRead);
      }
    }
    System.out.println("File saved successfully: " + outputFile.getAbsolutePath());
    byte[] fileData;
    try (FileInputStream fileInputStream = new FileInputStream(outputFile)) {
      fileData = new byte[(int) outputFile.length()];
      fileInputStream.read(fileData);
    }
    return fileData;
  }

  private Document processUploadedDocument(String filesName, String originalName, String uploadPath, String extension, byte[] bytes) {

    Document document = new Document(originalName, filesName,
        uploadPath + filesName, bytes, true);
    List<AIUser> users = aiUserRepository.findAllActive();
    document.setAuthorizedUsers(users);
    document.setOwner(sessionBean.getUser());
    document.setUploadDate(new Date());
    document.setMimeType(extension);
    document.setIsPrivate(false);
    document.setDocumentName(originalName);
    Document savedDocument = documentRepository.save(document);
    return savedDocument;
  }

  public List<CommonFileDto> getDocumentsList(String driveApiCode, String redirectURL) throws Exception {
    List<File> result = new ArrayList<File>();
    try {
      TokenResponse response = flow.newTokenRequest(driveApiCode).setRedirectUri(redirectURL).execute();
      credential = flow.createAndStoreCredential(response, "userID");
      client = new Drive.Builder(httpTransport, JSON_FACTORY, credential).setApplicationName(
          APPLICATION_NAME).build();

      Drive.Files.List request = client.files().list();
      do {
        try {

          FileList filesList = request.setFields("files(id, mimeType, name, thumbnailLink)").execute();
          result.addAll(filesList.getFiles());
          request.setPageToken(filesList.getNextPageToken());

        } catch (IOException e) {
          request.setPageToken(null);
        }

      } while (request.getPageToken() != null && request.getPageToken().length() > 0);
      return commonFileMapper.googleDriveFileListToCommonFileDtoList(result);
    } catch (Exception e) {
      throw e;
    }
  }

  public String authorizeGoogle(String redirectURL, ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws GeneralSecurityException, IOException {
    ThirdPartyConfiguration thirdPartyConfiguration = thirdPartyExternalEventMapper.thirdPartyConfigurationDtoToThirdPartyConfiguration(
        thirdPartyConfigurationDto);
    AuthorizationCodeRequestUrl authorizationUrl;
    try {
      String clientId = this.getCredentialsData(thirdPartyConfiguration.getConfiguration()).getOrDefault("clientId", "");
      String clientSecret = this.getCredentialsData(thirdPartyConfiguration.getConfiguration()).getOrDefault("clientSecret", "");
      GoogleClientSecrets.Details web = new GoogleClientSecrets.Details();
      web.setClientId(clientId);
      web.setClientSecret(clientSecret);
      clientSecrets = new GoogleClientSecrets().setWeb(web);
      httpTransport = GoogleNetHttpTransport.newTrustedTransport();
      flow = new GoogleAuthorizationCodeFlow.Builder(httpTransport, JSON_FACTORY, clientSecrets,
          Collections.singleton(DriveScopes.DRIVE)).build();
    } catch (UserNotFoundException e) {
      throw new RuntimeException(e);
    }

    authorizationUrl = flow.newAuthorizationUrl().setRedirectUri(redirectURL);

    return authorizationUrl.build();
  }


  private Map<String, String> getCredentialsData(String credentialsData)
      throws UserNotFoundException {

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
}
