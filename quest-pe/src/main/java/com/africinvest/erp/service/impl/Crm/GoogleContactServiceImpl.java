package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.GoogleContact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.thirdParty.ThirdPartyConfiguration;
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
import com.africinvest.erp.service.Crm.IGoogleContactService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.google.api.client.auth.oauth2.AuthorizationCodeRequestUrl;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.TokenResponse;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.people.v1.PeopleServiceScopes;
import com.google.api.services.people.v1.model.EmailAddress;
import com.google.api.services.people.v1.model.ListConnectionsResponse;
import com.google.api.services.people.v1.model.Person;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.GeneralSecurityException;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.io.FileUtils;
import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class GoogleContactServiceImpl implements IGoogleContactService {

  public static final int PAGE_SIZE = 1000;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IContactService contactService;
  private final IContactSaveService contactSaveService;
  private static final String APPLICATION_NAME = "Google People API Java Quickstart";
  private final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

  private final ContactRepository contactRepository;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final IParameterTypesService parameterTypesService;
  private final ThirdPartyConfigurationRepository thirdPartyConfigurationRepository;

  @Value("${calendar.api.googleRedirectURI:#{null}}")
  private String googleRedirectURI;
  @Value("${contact.api.googleRedirectURI:#{null}}")
  private String contactGoogleRedirectURI;
  @Value("${credentials.file.path:#{null}}")
  private String GOOGLE_CREDENTIALS_FILE_PATH;
  @Value("${contact.credentials.file.path:#{null}}")
  private String GOOGLE_CONTACT_CREDENTIALS_FILE_PATH;
  @Value("${credentials.dir.path:#{null}}")
  private String GOOGLE_CREDENTIALS_DIR_PATH;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  private String activationLLink = "";
  private GoogleAuthorizationCodeFlow flow;
  private Credential credential;
  private GoogleClientSecrets clientSecrets;
  private HttpTransport httpTransport;
  private String authCode;
  private com.google.api.services.people.v1.PeopleService client;

  private static ParameterDto findParameterWithAttribute(List<ParameterDto> jobTitles, String attribute) {
    return jobTitles.stream()
        .filter(parameterDto -> attribute.equalsIgnoreCase(parameterDto.getValue()))
        .findFirst()
        .orElse(null);
  }

  private static void setGoogleContactPhone(GoogleContact googleContact, ContactDto contactDto) {
    if (googleContact.getPhoneNumber() != null) {
      ContactInfoDto contactInfo = new ContactInfoDto();
      contactInfo.setMain(true);
      contactInfo.setValue(googleContact.getPhoneNumber());
      contactInfo.setInfoType(ContactInfoEnum.PHONE);
      contactDto.getInfos().add(contactInfo);
    }
  }

  private static void setGoogleContactEmail(GoogleContact googleContact, ContactDto contactDto) {
    if (googleContact.getEmailAddress() != null && googleContact.getEmailAddress().size() > 0) {
      ContactInfoDto contactInfo = new ContactInfoDto();
      contactInfo.setMain(true);
      contactInfo.setValue(googleContact.getEmailAddress().get(0));
      contactInfo.setInfoType(ContactInfoEnum.EMAIL);
      contactDto.getInfos().add(contactInfo);
    }
  }

  private static void setGoogleContactLastName(GoogleContact googleContact, ContactDto contactDto) {
    contactDto.setLastName(googleContact.getFamilyName() != null ? googleContact.getFamilyName() : null);
  }

  private static void setGoogleContactFirstName(GoogleContact googleContact, ContactDto contactDto) {
    contactDto.setFirstName(googleContact.getGivenName() != null ? googleContact.getGivenName() : null);
  }

  @Override
  public String authorize(String redirectURL, ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws GeneralSecurityException, IOException {
    AuthorizationCodeRequestUrl authorizationUrl;

    try {
      String clientId = this.getCredentialsData(thirdPartyConfigurationDto.getConfiguration()).getOrDefault("clientId", "");
      String clientSecret = this.getCredentialsData(thirdPartyConfigurationDto.getConfiguration()).getOrDefault("clientSecret", "");
      GoogleClientSecrets.Details web = new GoogleClientSecrets.Details();
      web.setClientId(clientId);
      web.setClientSecret(clientSecret);
      clientSecrets = new GoogleClientSecrets().setWeb(web);
      httpTransport = GoogleNetHttpTransport.newTrustedTransport();
      flow = new GoogleAuthorizationCodeFlow.Builder(httpTransport, JSON_FACTORY, clientSecrets,
          Collections.singleton(PeopleServiceScopes.CONTACTS)).build();
    } catch (UserNotFoundException e) {
      throw new RuntimeException(e);
    }

    authorizationUrl = flow.newAuthorizationUrl().setRedirectUri(redirectURL);

    return authorizationUrl.build();
  }

  @Override
  public void storeGoogleGeneratedCode(String code, String googleRedirectURI) throws IOException {
    this.authCode = code;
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

  @Override
  public List<GoogleContact> removeSavedContactsFromGoogleApiContacts() {
    List<GoogleContact> googleContacts = listContacts();
    List<Contact> savedContacts = getSavedContacts(googleContacts);
    Set<String> savedContactFullNames = savedContacts.stream()
        .map(contact -> contact.getFirstName() + " " + contact.getLastName())
        .collect(Collectors.toSet());

    googleContacts.removeIf(contact ->
        savedContactFullNames.contains(contact.getGivenName() + " " + contact.getFamilyName()));
    return googleContacts;
  }

  public List<Contact> getSavedContacts(List<GoogleContact> googleContacts) {
    List<Contact> contacts =
        contactRepository.findAllByFullNameIn(googleContacts.stream()
            .map(contact -> contact.getGivenName() + " " + contact.getFamilyName()).collect(Collectors.toList()));
    return contacts;
  }

  @Override
  public List<GoogleContact> listContacts() {
    try {
      TokenResponse response = flow.newTokenRequest(this.authCode).setRedirectUri(this.contactGoogleRedirectURI).execute();
      credential = flow.createAndStoreCredential(response, "userID");
      client = new com.google.api.services.people.v1.PeopleService.Builder(httpTransport, JSON_FACTORY, credential).setApplicationName(
          APPLICATION_NAME).build();

      ListConnectionsResponse connectionsResponse = client.people().connections()
          .list("people/me")
          .setPageSize(PAGE_SIZE)
          .setPersonFields(
              "names,emailAddresses,addresses,phoneNumbers,occupations,photos")
          .execute();

      List<Person> connections = connectionsResponse.getConnections();
      if (connections != null && connections.size() > 0) {
        List<GoogleContact> googleContacts = new ArrayList<>();
        for (Person person : connections) {
          GoogleContact googleContact = new GoogleContact();
          if (person.getResourceName() != null) {
            googleContact.setId(person.getResourceName()
                .substring(person.getResourceName().indexOf("/") + 1,
                    person.getResourceName().length()));
          }
          this.extractGoogleContactName(person, googleContact);
          this.extractGoogleContactPhone(person, googleContact);
          this.extractGoogleContactEmail(person, googleContact);
          this.extractGoogleContactAddresses(person, googleContact);
          this.extractGoogleContactPhoto(person, googleContact);
          this.extractGoogleContactJobTitle(person, googleContact);

          googleContacts.add(googleContact);
        }
        return googleContacts;
      } else {
        System.out.println("No connections found.");
        return new ArrayList<>();
      }
    } catch (IOException e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  private void extractGoogleContactPhoto(Person person, GoogleContact googleContact) {
    if (person.getPhotos() != null && !person.getPhotos().isEmpty()) {
      String photoUrl = person.getPhotos().get(0).getUrl();
      googleContact.setProfilePicturePath(photoUrl);
    }
  }

  private void extractGoogleContactJobTitle(Person person, GoogleContact googleContact) {
    if (person.getOrganizations() != null && !person.getOrganizations().isEmpty()) {
      googleContact.setOccupation(person.getOrganizations().get(0).getTitle());
    }
  }

  private void extractGoogleContactAddresses(Person person, GoogleContact googleContact) {
    if (person.getAddresses() != null) {
      if (person.getAddresses().get(0).getStreetAddress() != null) {
        googleContact.setStreetAddress(
            person.getAddresses().get(0).getStreetAddress().toString());
      }
      if (person.getAddresses().get(0).getCity() != null) {
        googleContact.setCity(person.getAddresses().get(0).getCity().toString());
      }
      if (person.getAddresses().get(0).getCountryCode() != null) {
        googleContact.setCountryCode(
            person.getAddresses().get(0).getCountryCode().toString());
      }
      if (person.getAddresses().get(0).getPostalCode() != null) {
        googleContact.setPostalCode(person.getAddresses().get(0).getPostalCode().toString());
      }
      if (person.getAddresses().get(0).getCountry() != null) {
        googleContact.setCountry(person.getAddresses().get(0).getCountry().toString());
      }
    }
  }

  private void extractGoogleContactEmail(Person person, GoogleContact googleContact) {
    if (person.getEmailAddresses() != null) {
      List<String> emails = new ArrayList<>();
      for (EmailAddress email : person.getEmailAddresses()) {
        emails.add(email.getValue());
      }
      googleContact.setEmailAddress(emails);
    }
  }

  private void extractGoogleContactPhone(Person person, GoogleContact googleContact) {
    if (person.getPhoneNumbers() != null) {
      googleContact.setPhoneNumber(person.getPhoneNumbers().get(0).getValue().toString());
    }
  }

  private void extractGoogleContactName(Person person, GoogleContact googleContact) {
    if (person.getNames() != null) {
      if (person.getNames().get(0).getFamilyName() != null) {
        googleContact.setFamilyName(person.getNames().get(0).getFamilyName().toString());
      }
      if (person.getNames().get(0).getGivenName() != null) {
        googleContact.setGivenName(person.getNames().get(0).getGivenName().toString());
      }
    }
  }

  private ContactDto saveContact(ContactDto contactDto) throws AfricinvestEntitySummaryNotFoundException {
    ContactDto savedContactDto = contactSaveService.saveContact(contactDto);
    if (contactDto.getKyc() == null) {
      contactDto.setKyc(new KycContactDto());
    }
    contactDto.getKyc().setContact(savedContactDto.getId());
    savedContactDto.setKyc(contactDto.getKyc());
    contactService.saveKycContact(savedContactDto.getKyc());
    return savedContactDto;
  }

  @Override
  public List<ContactDto> saveContacts(List<GoogleContact> googleContacts) {
    List<ContactDto> googleContactsDtos = new ArrayList<>();
    for (GoogleContact googleContact : googleContacts) {
      ContactDto contactDto = new ContactDto();

      this.setGoogleContactFirstName(googleContact, contactDto);
      this.setGoogleContactLastName(googleContact, contactDto);
      this.setGoogleContactEmail(googleContact, contactDto);
      this.setGoogleContactPhone(googleContact, contactDto);
      this.setGoogleContactPhoto(googleContact, contactDto);
      this.setGoogleContactJobTitle(googleContact, contactDto);

      try {
        googleContactsDtos.add(saveContact(contactDto));
      } catch (AfricinvestEntitySummaryNotFoundException e) {
        logger.error("An error occurred", e);
      }
    }
    return googleContactsDtos;
  }

  private void setGoogleContactJobTitle(GoogleContact googleContact, ContactDto contactDto) {
    List<ParameterDto> jobTitles = this.getContactJobTitleParameters();
    if (googleContact.getOccupation() != null) {
      ParameterDto jobTitle = this.getPresentJobTitleParameter(googleContact.getOccupation(), jobTitles);
      contactDto.setJobTitle(jobTitle);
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

  private void setGoogleContactPhoto(GoogleContact googleContact, ContactDto contactDto) {
    if (googleContact.getProfilePicturePath() != null) {
      String uniqueName = com.africinvest.utils.FileUtils.generateUniqueFileName();
      String fileName = uploadPath + uniqueName + ".png";
      try {
        FileUtils.copyURLToFile(new URL(googleContact.getProfilePicturePath()), new File(fileName));
      } catch (IOException e) {
        logger.error("An error occurred", e);
      }
      Document document = new Document(uniqueName, uniqueName, fileName);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(documentRepository.save(document));
      contactDto.setProfilePicture(documentDto);
    }
  }

  @Override
  public void uploadGoogleCredentialsJSONFile(MultipartFile file,
      Principal principal, String googleCredentialsDirPath, String googleCredentialsFilePath) {
    try {
      if (!Objects.equals(file.getContentType(), MediaType.APPLICATION_JSON_VALUE)) {
        throw new IllegalArgumentException("Invalid file type. Expected JSON.");
      }
      Path directory = Path.of(googleCredentialsDirPath);
      if (!Files.exists(directory)) {
        Files.createDirectories(directory);
      }
      Path targetPath = Path.of(googleCredentialsFilePath);
      Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
      this.generateActivationLink(targetPath, principal);

    } catch (IOException | JSONException e) {
      logger.error("An error occurred", e);
    } catch (UserNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void saveGoogleCredentials(MultipartFile file, String configName, Principal principal) {
    try {
      String fileContent = new String(file.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
      this.saveCredentials(fileContent, configName, principal);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public Boolean checkDuplicateContactFirstNameAndLastName(List<GoogleContact> googleContacts) {

    boolean hasDuplicates = googleContacts.stream()
        .collect(Collectors.groupingBy(
            contact -> contact.getGivenName() + " " + contact.getFamilyName(),
            Collectors.counting()
        ))
        .values()
        .stream()
        .anyMatch(count -> count > 1);

    return hasDuplicates;
  }

  private void saveCredentials(String fileContent, String configName, Principal principal) {
    ThirdPartyConfiguration thirdPartyConfiguration = new ThirdPartyConfiguration(configName, "", fileContent, new Date(), "GOOGLE");
    thirdPartyConfigurationRepository.save(thirdPartyConfiguration);
  }

  @Async
  public void generateActivationLink(Path credentialsPath, Principal principal)
      throws IOException, UserNotFoundException {
    String jsonString = Files.readString(credentialsPath);
    Gson gson = new Gson();
    JsonObject jsonObject = gson.fromJson(jsonString, JsonObject.class);
    JsonObject webObject = jsonObject.getAsJsonObject("web");
    String clientId = webObject.get("client_id").getAsString();
    String redirectUri = webObject.getAsJsonArray("redirect_uris").get(0).getAsString();
    String authUrl = "https://accounts.google.com/o/oauth2/auth?access_type=offline&client_id=%s&redirect_uri=%s&response_type=code&scope=https://www.googleapis.com/auth/calendar".formatted(
        clientId, redirectUri);
    activationLLink = authUrl;
  }
}