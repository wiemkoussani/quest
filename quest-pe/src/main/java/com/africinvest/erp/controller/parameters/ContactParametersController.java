package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.crm.ContactFilterParametersDto;
import com.africinvest.erp.dto.crm.ContactParametersDto;
import com.africinvest.erp.dto.crm.RelationParametersDto;
import com.africinvest.erp.service.Crm.IContactParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters/contacts")
public class ContactParametersController {

  private final IContactParameterService contactParameterService;

  @GetMapping(value = "/filter")
  public ResponseEntity<ContactFilterParametersDto> getContactFilterParameters() {
    return new ResponseEntity<>(
        contactParameterService.getcontactFilterParameters(), HttpStatus.OK);
  }

  @GetMapping(value = "/relations")
  public ResponseEntity<RelationParametersDto> getRelationParameters() {
    return new ResponseEntity<>(
        contactParameterService.getRelationParameter(), HttpStatus.CREATED);

  }

  @GetMapping()
  public ResponseEntity<ContactParametersDto> getContactParameters() {
    return new ResponseEntity<>(
        contactParameterService.getContactParameter(), HttpStatus.CREATED);

  }
}
