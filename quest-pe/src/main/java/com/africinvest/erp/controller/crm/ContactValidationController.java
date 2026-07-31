package com.africinvest.erp.controller.crm;


import com.africinvest.erp.dto.crm.ContactFullNameValidationResultDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.service.Crm.IContactValidationService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/contacts")
public class ContactValidationController {

  private final IContactValidationService contactValidationService;


  private String alreadyExists = "alreadyExists";


  @PostMapping(value = "/{contactId}/infos/validate")
  Map<String, Boolean> infoValidation(@PathVariable Long contactId,
      @RequestParam(name = "contactType", required = true) ContactInfoEnum infoType,
      @RequestBody String info) {
    Map<String, Boolean> map = new HashMap<>();
    map.put(alreadyExists, contactValidationService.validateInfo(contactId, info, infoType));
    return map;
  }

  @PostMapping(value = "/check/existence/{contactId}")
  public ResponseEntity<Map<String, Boolean>> verifyContactExistence(
      @PathVariable Long contactId) {
    return new ResponseEntity<>(
        contactValidationService.verifyContactExistence(contactId), HttpStatus.OK);

  }

  @PostMapping(value = "/check/full-name-existence")
  public ResponseEntity<ContactFullNameValidationResultDto> checkContactFullNameExistence(
      @RequestBody(required = true) Map<String, String> fullName) {
    return new ResponseEntity<>(
        contactValidationService.checkContactFullNameExistence(fullName), HttpStatus.OK);
  }

}
