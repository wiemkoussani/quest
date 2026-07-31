package com.africinvest.erp.controller.crm;

import com.africinvest.erp.domain.crm.GoogleContact;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.service.impl.Crm.GoogleContactServiceImpl;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp")
@RequiredArgsConstructor
public class GoogleContactController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final GoogleContactServiceImpl googleContactService;

  /*** List Contacts ****/
  @GetMapping("/google/contacts")
  public List<GoogleContact> contacts() {
    return googleContactService.listContacts();
  }

  @PostMapping("/google/save")
  public ResponseEntity<List<ContactDto>> saveGoogleContacts(@RequestBody List<GoogleContact> googleContacts) {
    try {
      return ResponseEntity.ok(googleContactService.saveContacts(googleContacts));
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return ResponseEntity.status(500).body(googleContactService.saveContacts(googleContacts));
    }
  }

  @PostMapping("/google/check/names-duplication")
  public ResponseEntity<Boolean> checkDuplicateContactFirstNameAndLastName(@RequestBody List<GoogleContact> googleContacts) {
    return ResponseEntity.ok(googleContactService.checkDuplicateContactFirstNameAndLastName(googleContacts));
  }
}
