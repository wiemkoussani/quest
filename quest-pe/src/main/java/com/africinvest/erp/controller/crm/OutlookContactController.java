package com.africinvest.erp.controller.crm;

import com.africinvest.erp.domain.crm.OutlookContact;
import com.africinvest.erp.dto.apiConfiguration.MicrosoftCredentials;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.thirdParty.ThirdPartyConfigurationDto;
import com.africinvest.erp.service.Crm.IOutlookContactService;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/erp")
@RequiredArgsConstructor
public class OutlookContactController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IOutlookContactService outlookContactService;

  @Value("${microsoft.credentials.directory.path:#{null}}")
  private String MICROSOFT_CREDENTIALS_DIRECTORY_PATH;

  @Value("${contact.microsoft.credentials.filename:#{null}}")
  private String CONTACT_MICROSOFT_CREDENTIALS_FILE_NAME;


  @PostMapping("/outlook/contacts/import/list")
  public List<OutlookContact> contacts(@RequestBody ThirdPartyConfigurationDto thirdPartyConfigurationDto) {
    return outlookContactService.listContacts(thirdPartyConfigurationDto);
  }

  @PostMapping("/microsoft/outlook")
  public ResponseEntity<Map<String, String>> createMicrosoftCredentialsJSONFile(
      @RequestBody MicrosoftCredentials microsoft) {
    try {
      Map<String, String> response = outlookContactService.createMicrosoftCredentialsJsonFile(
          microsoft,
          MICROSOFT_CREDENTIALS_DIRECTORY_PATH,
          CONTACT_MICROSOFT_CREDENTIALS_FILE_NAME
      );
      return ResponseEntity.ok(response);
    } catch (IOException e) {
      Map<String, String> response = new HashMap<>();
      response.put("status", "error");
      response.put("message", e.getMessage());
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @PostMapping("/microsoft/outlook/save")
  public ResponseEntity<List<ContactDto>> saveGoogleContacts(@RequestBody List<OutlookContact> outlookContacts,
      @RequestParam Long thirdPartyConfigurationId) {
    try {
      return ResponseEntity.ok(outlookContactService.saveContacts(outlookContacts, thirdPartyConfigurationId));
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(outlookContactService.saveContacts(outlookContacts, thirdPartyConfigurationId));
    }
  }

  @PostMapping("/microsoft/check/names-duplication")
  public ResponseEntity<Boolean> checkContactsDuplicateNames(@RequestBody List<OutlookContact> outlookContacts) {
    return ResponseEntity.ok(outlookContactService.checkContactsDuplicateNames(outlookContacts));
  }
}
