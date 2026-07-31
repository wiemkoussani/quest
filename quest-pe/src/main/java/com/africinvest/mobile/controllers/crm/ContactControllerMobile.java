package com.africinvest.mobile.controllers.crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.crm.ContactFilterDto;
import com.africinvest.erp.dto.crm.ContactFilterParametersDto;
import com.africinvest.erp.dto.crm.ContactParametersDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.service.Crm.IContactInfoService;
import com.africinvest.erp.service.Crm.IContactMobileService;
import com.africinvest.erp.service.Crm.IContactParameterService;
import com.africinvest.erp.service.Crm.IContactSaveService;
import com.africinvest.mobile.dto.crm.ContactGridMobileDto;
import com.africinvest.mobile.dto.crm.ContactMobileDto;
import java.util.HashMap;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mobile/contacts")
public class ContactControllerMobile {


  @Autowired
  private IContactSaveService contactSaveService;


  @Autowired
  private IContactMobileService contactMobileService;

  @Autowired
  private IContactParameterService contactParameterService;

  @Autowired
  private IContactInfoService contactInfoService;

  @PostMapping(value = "/contactPage")
  public ResponseEntity<ResultListWrapper<ContactGridMobileDto>> getContactPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ContactFilterDto filter) throws NoSuchFieldException {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        contactMobileService.getContactPageMobile(filter, pageRequest, specificationConfig),
        HttpStatus.OK);
  }

  @GetMapping("/{id:^[0-9]*$}")
  public ResponseEntity<ContactMobileDto> getContact(@PathVariable Long id) {
    ResponseEntity<ContactMobileDto> response = new ResponseEntity<ContactMobileDto>(
        HttpStatus.NOT_FOUND);
    if (id != null) {
      try {
        ContactMobileDto contactDto = contactMobileService.getContactMobile(id);
        return new ResponseEntity<ContactMobileDto>(contactDto, HttpStatus.OK);
      } catch (ContactNotFoundException e) {
        return response;
      }
    }
    return response;
  }

  @GetMapping("/filterParameters")
  public ResponseEntity<ContactFilterParametersDto> getContactFilterParameters() {
    return new ResponseEntity<ContactFilterParametersDto>(
        contactParameterService.getcontactFilterParameters(),
        HttpStatus.OK);
  }

  @PostMapping("/testMailValidation")
  Map<String, Boolean> testMailValidation(@RequestBody String email) {
    Map<String, Boolean> map = new HashMap<String, Boolean>();
    map.put("alreadyExists", contactInfoService.mailAlreadyExists(email));
    return map;
  }

  @GetMapping("/parameters")
  public ResponseEntity<ContactParametersDto> getContactParameters() {
    ResponseEntity<ContactParametersDto> contactParameters = new ResponseEntity<ContactParametersDto>(
        contactParameterService.getContactParameter(), HttpStatus.CREATED);
    return contactParameters;
  }

  @PostMapping
  @PreAuthorize(value = "hasPermission(#user,'AddContact')")
  public ResponseEntity<ContactDto> postContact(@Valid @RequestBody ContactDto contact) throws AfricinvestEntitySummaryNotFoundException {
    ResponseEntity<ContactDto> contactDto = null;
    if (contact != null) {
      contactDto = new ResponseEntity<ContactDto>(contactSaveService.saveContact(contact),
          HttpStatus.CREATED);
    }
    return contactDto;
  }
}
