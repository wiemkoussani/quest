package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.crm.GoogleContact;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.Principal;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface IGoogleContactService {

  String authorize(String redirectURL, ThirdPartyConfigurationDto thirdPartyConfigurationDto)
      throws GeneralSecurityException, IOException;

  void storeGoogleGeneratedCode(String code, String googleRedirectURI) throws IOException;

  List<GoogleContact> removeSavedContactsFromGoogleApiContacts();

  List<GoogleContact> listContacts();

  List<ContactDto> saveContacts(List<GoogleContact> googleContacts);

  void uploadGoogleCredentialsJSONFile(MultipartFile file,
      Principal principal, String googleCredentialsDirPath, String googleCredentialsFilePath);

  void saveGoogleCredentials(MultipartFile file, String configName,
      Principal principal);

  Boolean checkDuplicateContactFirstNameAndLastName(List<GoogleContact> googleContacts);
}
