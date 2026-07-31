package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ExternalEventMapper;
import com.africinvest.erp.converters.mappers.externalEvent.ThirdPartyExternalEventMapper;
import com.africinvest.erp.domain.crm.OutlookContact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
import com.africinvest.erp.dto.apiConfiguration.MicrosoftCredentials;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.dto.crm.KycContactDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.thirdParty.ThirdPartyConfigurationRepository;
import com.africinvest.erp.service.Crm.IContactSaveService;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.erp.service.Crm.IOutlookContactService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.azure.identity.ClientSecretCredential;
import com.azure.identity.ClientSecretCredentialBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.microsoft.graph.authentication.TokenCredentialAuthProvider;
import com.microsoft.graph.models.Contact;
import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.requests.ContactCollectionPage;
import com.microsoft.graph.requests.GraphServiceClient;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutlookContactServiceImpl implements IOutlookContactService {

  public static final int PHOTO_BUFFER_SIZE = 1024;
  public static final int BASE64_ENCODING_BUFFER_SIZE = 1024;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  @Value("${microsoft.credentials.directory.path:#{null}}")
  private final String MICROSOFT_CREDENTIALS_DIRECTORY_PATH;
  @Value("${contact.microsoft.credentials.filename:#{null}}")
  private final String CONTACT_MICROSOFT_CREDENTIALS_FILE_NAME;
  private final ThirdPartyConfigurationRepository thirdPartyConfigurationRepository;
  private final ExternalEventMapper externalEventMapper;
  private final ThirdPartyExternalEventMapper thirdPartyExternalEventMapper;
  private final IContactService contactService;
  private final IContactSaveService contactSaveService;
  private final ContactRepository contactRepository;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final IParameterTypesService parameterTypesService;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  private static String encodePhotoToBase64(InputStream photoStream) throws Exception {
    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
    byte[] buffer = new byte[BASE64_ENCODING_BUFFER_SIZE];
    int bytesRead;
    while ((bytesRead = photoStream.read(buffer)) != -1) {
      byteArrayOutputStream.write(buffer, 0, bytesRead);
    }
    byte[] photoBytes = byteArrayOutputStream.toByteArray();
    return Base64.getEncoder().encodeToString(photoBytes);
  }

  private static ParameterDto findParameterWithAttribute(List<ParameterDto> jobTitles, String attribute) {
    return jobTitles.stream()
        .filter(parameterDto -> attribute.equalsIgnoreCase(parameterDto.getValue()))
        .findFirst()
        .orElse(null);
  }

  @Override
  public List<OutlookContact> listContacts(ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    try {
      Map<String, String> credentialsMap = this.getCredentialsData(thirdPartyConfigurationDto.getConfiguration());
      String clientId = credentialsMap.getOrDefault("clientId", "");
      String secret = credentialsMap.getOrDefault("secret", "");
      String tenantId = credentialsMap.getOrDefault("tenantId", "");
      String username = credentialsMap.getOrDefault("username", "");

      List<OutlookContact> outlookContacts = new ArrayList<>();
      List<String> scopes = new ArrayList<>();
      scopes.add("https://graph.microsoft.com/.default");
      final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
          .clientId(clientId)
          .clientSecret(secret)
          .tenantId(tenantId)
          .build();

      final TokenCredentialAuthProvider tokenCredentialAuthProvider = new TokenCredentialAuthProvider(scopes, clientSecretCredential);

      final GraphServiceClient graphClient =
          GraphServiceClient
              .builder()
              .authenticationProvider(tokenCredentialAuthProvider)
              .buildClient();

      ContactCollectionPage contacts = graphClient.users(username).contacts()
          .buildRequest()
          .get();

      this.listOutlookContactsInfos(contacts, outlookContacts, clientId, secret, tenantId, username);
      this.removeSavedContactsFromMicrosoftApiContacts(outlookContacts);
      return outlookContacts;
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  private Map<String, String> getCredentialsData(String credentialsData)
      throws UserNotFoundException {

    Map<String, String> clientData = new HashMap<>();

    Gson gson = new Gson();
    JsonObject jsonObject = gson.fromJson(credentialsData, JsonObject.class);

    String clientId = jsonObject.get("clientId").getAsString();
    String tenantId = jsonObject.get("tenantId").getAsString();
    String secret = jsonObject.get("secret").getAsString();
    String username = jsonObject.get("username").getAsString();

    clientData.put("clientId", clientId);
    clientData.put("tenantId", tenantId);
    clientData.put("secret", secret);
    clientData.put("username", username);

    return clientData;
  }

  private void listOutlookContactsInfos(ContactCollectionPage contacts, List<OutlookContact> outlookContacts,
      String clientId,
      String secret,
      String tenantId,
      String username
  ) {
    for (Contact contact : contacts.getCurrentPage()) {
      OutlookContact newContact = new OutlookContact();
      newContact.setId(contact.id != null ? contact.id : null);
      newContact.setGivenName(contact.givenName != null ? contact.givenName : null);
      newContact.setFamilyName(contact.surname != null ? contact.surname : null);
      if (contact.homeAddress != null) {
        if (contact.homeAddress.city != null) {
          newContact.setCity(contact.homeAddress.city);
        }
        if (contact.homeAddress.street != null) {
          newContact.setStreetAddress(contact.homeAddress.street);
        }
        if (contact.homeAddress.postalCode != null) {
          newContact.setPostalCode(contact.homeAddress.postalCode);
        }
      }
      if (contact.emailAddresses != null) {
        List<String> emails = new ArrayList<>();
        for (EmailAddress email : contact.emailAddresses) {
          emails.add(email.address.trim());
        }
        newContact.setEmailAddress(emails);
      }
      newContact.setPhoneNumber(contact.mobilePhone != null ? contact.mobilePhone.trim() : null);
      newContact.setJobTitle(contact.jobTitle != null ? contact.jobTitle.toString() : null);

      if (newContact.getId() != null) {
        List<String> scopes = Arrays.asList("https://graph.microsoft.com/.default");
        final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
            .clientId(clientId)
            .clientSecret(secret)
            .tenantId(tenantId)
            .build();
        final TokenCredentialAuthProvider tokenCredentialAuthProvider = new TokenCredentialAuthProvider(scopes, clientSecretCredential);

        final GraphServiceClient graphClient =
            GraphServiceClient
                .builder()
                .authenticationProvider(tokenCredentialAuthProvider)
                .buildClient();
        try {
          InputStream photoStream = graphClient
              .users(username)
              .contacts(newContact.getId())
              .photo()
              .content()
              .buildRequest()
              .get();

          String photoBase64 = null;
          if (photoStream != null) {
            photoBase64 = this.encodePhotoToBase64(photoStream);
          }
          newContact.setProfilePicturePath(photoBase64);
        } catch (com.microsoft.graph.http.GraphServiceException e) {
          newContact.setProfilePicturePath(null);
        } catch (Exception e) {
          newContact.setProfilePicturePath(null);
        }
      }
      outlookContacts.add(newContact);
    }
  }

  public void removeSavedContactsFromMicrosoftApiContacts(List<OutlookContact> outlookContacts) {
    List<com.africinvest.erp.domain.crm.Contact> savedContacts = this.getExistingContacts(outlookContacts);
    Set<String> savedContactFullNames = savedContacts.stream()
        .map(contact -> contact.getFirstName() + " " + contact.getLastName())
        .collect(Collectors.toSet());

    outlookContacts.removeIf(contact -> {
      String fullName = contact.getGivenName() + " " + contact.getFamilyName();
      return savedContactFullNames.contains(fullName);
    });
  }

  private List<com.africinvest.erp.domain.crm.Contact> getExistingContacts(List<OutlookContact> outlookContacts) {
    List<com.africinvest.erp.domain.crm.Contact> contacts =
        contactRepository.findAllByFullNameIn(outlookContacts.stream()
            .map(contact -> contact.getGivenName() + " " + contact.getFamilyName()).collect(Collectors.toList()));
    return contacts;
  }

  @Override
  @Transactional
  public List<ContactDto> saveContacts(List<OutlookContact> outlookContacts, Long thirdPartyConfigurationId) {
    ThirdPartyConfigurationDto thirdPartyConfigurationDto = thirdPartyExternalEventMapper.thirdPartyConfigurationToThirdPartyConfigurationDto(
        thirdPartyConfigurationRepository.findById(thirdPartyConfigurationId).orElse(null));
    List<ContactDto> savedContactsDtos = new ArrayList<>();
    for (OutlookContact outlookContact : outlookContacts) {
      ContactDto contactDto = new ContactDto();
      this.setOutlookContactFirstName(outlookContact, contactDto);
      this.setOutlookContactLastName(outlookContact, contactDto);
      this.setOutlookContactEmail(outlookContact, contactDto);
      this.setOutlookContactPhoneNumber(outlookContact, contactDto);
      if (outlookContact.getId() != null) {
        this.importOutlookContactPhoto(outlookContact, contactDto, thirdPartyConfigurationDto);
      }
      this.setOutlookContactJobTitle(outlookContact, contactDto);
      try {
        savedContactsDtos.add(saveContact(contactDto));
      } catch (AfricinvestEntitySummaryNotFoundException e) {
        logger.error("An error occurred", e);
      }
    }
    return savedContactsDtos;
  }

  private void setOutlookContactJobTitle(OutlookContact outlookContact, ContactDto contactDto) {
    List<ParameterDto> jobTitles = this.getContactJobTitleParameters();
    if (outlookContact.getJobTitle() != null) {
      ParameterDto jobTitle = this.getPresentJobTitleParameter(outlookContact.getJobTitle(), jobTitles);
      contactDto.setJobTitle(jobTitle);
    }
  }

  private void setOutlookContactPhoneNumber(OutlookContact outlookContact, ContactDto contactDto) {
    if (outlookContact.getPhoneNumber() != null) {
      ContactInfoDto contactInfo = new ContactInfoDto();
      contactInfo.setMain(true);
      contactInfo.setValue(outlookContact.getPhoneNumber());
      contactInfo.setInfoType(ContactInfoEnum.PHONE);
      contactDto.getInfos().add(contactInfo);
    }
  }

  private void setOutlookContactEmail(OutlookContact outlookContact, ContactDto contactDto) {
    if (outlookContact.getEmailAddress() != null && outlookContact.getEmailAddress().size() > 0) {
      ContactInfoDto contactInfo = new ContactInfoDto();
      contactInfo.setMain(true);
      contactInfo.setValue(outlookContact.getEmailAddress().get(0));
      contactInfo.setInfoType(ContactInfoEnum.EMAIL);
      contactDto.getInfos().add(contactInfo);
    }
  }

  private void setOutlookContactLastName(OutlookContact outlookContact, ContactDto contactDto) {
    if (outlookContact.getFamilyName() != null) {
      contactDto.setLastName(outlookContact.getFamilyName());
    }
  }

  private void setOutlookContactFirstName(OutlookContact outlookContact, ContactDto contactDto) {
    if (outlookContact.getGivenName() != null) {
      contactDto.setFirstName(outlookContact.getGivenName());
    }
  }

  @Transactional
  public void importOutlookContactPhoto(OutlookContact outlookContact, ContactDto contactDto,
      ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    try {
      Map<String, String> credentialsMap = this.getCredentialsData(thirdPartyConfigurationDto.getConfiguration());
      String clientId = credentialsMap.getOrDefault("clientId", "");
      String secret = credentialsMap.getOrDefault("secret", "");
      String tenantId = credentialsMap.getOrDefault("tenantId", "");
      String username = credentialsMap.getOrDefault("username", "");

      List<String> scopes = Arrays.asList("https://graph.microsoft.com/.default");
      final ClientSecretCredential clientSecretCredential = new ClientSecretCredentialBuilder()
          .clientId(clientId)
          .clientSecret(secret)
          .tenantId(tenantId)
          .build();
      final TokenCredentialAuthProvider tokenCredentialAuthProvider = new TokenCredentialAuthProvider(scopes, clientSecretCredential);

      final GraphServiceClient graphClient =
          GraphServiceClient
              .builder()
              .authenticationProvider(tokenCredentialAuthProvider)
              .buildClient();
      InputStream photoStream = graphClient
          .users(username)
          .contacts(outlookContact.getId())
          .photo()
          .content()
          .buildRequest()
          .get();
      String uniqueName = outlookContact.getId() + ".png";
      String fileName = uploadPath + uniqueName;

      savePhotoToFile(photoStream, fileName);
      Document document = new Document(uniqueName, uniqueName, fileName);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(documentRepository.save(document));
      contactDto.setProfilePicture(documentDto);
    } catch (Exception e) {
      contactDto.setProfilePicture(null);
    }
  }

  private List<ParameterDto> getContactJobTitleParameters() {
    return parameterTypesService.getCollectionByType(ParameterTypeEnum.CONTACT_JOB);
  }

  private ParameterDto getPresentJobTitleParameter(String jobTitle, List<ParameterDto> jobTitles) {
    ParameterDto matchingElement = jobTitles.stream()
        .filter(parameterDto -> jobTitle.equalsIgnoreCase(parameterDto.getValue()))
        .findFirst()
        .orElseGet(() -> this.findParameterWithAttribute(jobTitles, "OTHER"));
    return matchingElement;
  }

  private void savePhotoToFile(InputStream photoStream, String filePath) throws Exception {
    Files.createDirectories(Path.of(filePath).getParent());
    try (FileOutputStream out = new FileOutputStream(filePath)) {
      byte[] buffer = new byte[PHOTO_BUFFER_SIZE];
      int bytesRead;
      while ((bytesRead = photoStream.read(buffer)) != -1) {
        out.write(buffer, 0, bytesRead);
      }
    } finally {
      if (photoStream != null) {
        photoStream.close();
      }
    }
  }

  @Transactional
  public ContactDto saveContact(ContactDto contactDto) throws AfricinvestEntitySummaryNotFoundException {
    ContactDto savedContactDto = contactSaveService.saveContact(contactDto);
    if (contactDto.getKyc() == null) {
      contactDto.setKyc(new KycContactDto());
    }
    contactDto.getKyc().setContact(savedContactDto.getId());
    savedContactDto.setKyc(contactDto.getKyc());
    contactService.saveKycContact(savedContactDto.getKyc());
    return contactDto;
  }

  @Override
  public Map<String, String> createMicrosoftCredentialsJsonFile(MicrosoftCredentials microsoft,
      String microsoftCredentialsDirectoryPath,
      String contactMicrosoftCredentialsFileName) throws IOException {

    Map<String, String> response = new HashMap<>();
    ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writeValueAsString(microsoft);

    Path directory = Path.of(microsoftCredentialsDirectoryPath);
    if (!Files.exists(directory)) {
      Files.createDirectories(directory);
    }

    File file = new File(microsoftCredentialsDirectoryPath, contactMicrosoftCredentialsFileName);
    try (FileWriter writer = new FileWriter(file)) {
      writer.write(json);
    }

    response.put("status", "success");
    return response;

  }

  @Override
  public void saveMicrosoftCredentials(MicrosoftCredentials microsoft) throws JsonProcessingException {
    String configContent = this.createConfigurationAsString(microsoft);
    ThirdPartyConfiguration thirdPartyConfiguration = new ThirdPartyConfiguration(microsoft.getConfigName(), "", configContent, new Date(),
        "MICROSOFT");
    thirdPartyConfigurationRepository.save(thirdPartyConfiguration);
  }

  @Override
  public Boolean checkContactsDuplicateNames(List<OutlookContact> outlookContacts) {
    boolean hasDuplicates = outlookContacts.stream()
        .collect(Collectors.groupingBy(
            contact -> contact.getGivenName() + " " + contact.getFamilyName(),
            Collectors.counting()
        ))
        .values()
        .stream()
        .anyMatch(count -> count > 1);

    return hasDuplicates;
  }

  private String createConfigurationAsString(MicrosoftCredentials microsoft) throws JsonProcessingException {
    ObjectMapper objectMapper = new ObjectMapper();
    String json = objectMapper.writeValueAsString(microsoft);
    return json;

  }
}
