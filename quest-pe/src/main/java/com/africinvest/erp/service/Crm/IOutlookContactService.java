package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.crm.OutlookContact;
import com.africinvest.erp.dto.apiConfiguration.MicrosoftCredentials;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import jakarta.transaction.Transactional;

public interface IOutlookContactService {

  List<OutlookContact> listContacts(ThirdPartyConfigurationDto thirdPartyConfigurationDto);

  @Transactional
  List<ContactDto> saveContacts(List<OutlookContact> outlookContacts, Long thirdPartyConfigurationDto);

  Map<String, String> createMicrosoftCredentialsJsonFile(MicrosoftCredentials microsoft,
      String microsoftCredentialsDirectoryPath,
      String contactMicrosoftCredentialsFileName) throws IOException;

  void saveMicrosoftCredentials(MicrosoftCredentials microsoft) throws JsonProcessingException;

  Boolean checkContactsDuplicateNames(List<OutlookContact> outlookContacts);
}
