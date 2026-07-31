package com.africinvest.erp.controller.outlook;

import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.dto.commons.OutlookContactFilterParametersDto;
import com.africinvest.erp.dto.commons.OutlookContactParametersDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.service.outlook.IOutlookContactConflictResolverService;
import com.africinvest.erp.service.outlook.IOutlookContactsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/outlook/contacts")
public class OutlookContactsController {

  private final IOutlookContactsService outlookContactsService;
  private final IOutlookContactConflictResolverService outlookContactConflictResolverService;


  @GetMapping(value = "/parameters")
  public ResponseEntity<OutlookContactParametersDto> getContactParameters() {
    return new ResponseEntity<>(outlookContactsService.getContactParameters(),
        HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<OutlookContactDto> saveContact(@RequestBody OutlookContactDto contactDto) {

    Long conflictContactId = outlookContactConflictResolverService.checkConflict(contactDto);
    if (conflictContactId != 0L) {
      ConflictedOutlookContact conftlictedOutlookContact = outlookContactConflictResolverService
          .saveOutlookContact(contactDto, conflictContactId);

      return new ResponseEntity<>(
          outlookContactsService.toOutlookContactDto(conftlictedOutlookContact),
          HttpStatus.CREATED);
    } else {

      return new ResponseEntity<>(outlookContactsService.saveContact(contactDto),
          HttpStatus.CREATED);
    }

  }


  @PostMapping(value = "/list")
  public ResponseEntity<ResultListWrapper<ContactGridDto>> getContactsByPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "user") String username,
      @RequestBody ContactFilterDto filter) {
    return new ResponseEntity<>(
        outlookContactsService.getContactsByPage(pageNumber, username, filter),
        HttpStatus.OK);
  }

  @GetMapping(value = "/filter/parameters")
  public ResponseEntity<OutlookContactFilterParametersDto> getContactFilterParameters() {
    return new ResponseEntity<>(
        outlookContactsService.getContactFilterParameters(),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<ContactGridDto>> getFilteredContacts(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestBody ContactFilterDto filter) {
    return new ResponseEntity<>(
        outlookContactsService.getFilteredContacts(filter, page),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{contactId}/activities")
  public ResponseEntity<ResultListWrapper<ActivityDto>> getContactActivities(
      @PathVariable Long contactId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page) {
    return new ResponseEntity<>(
        outlookContactsService.getContactActivities(contactId, page),
        HttpStatus.OK);
  }

  @GetMapping(value = "/emails")
  public ResponseEntity<List<String>> getAllEmails() {
    return new ResponseEntity<>(outlookContactsService.getContactEmails(), HttpStatus.OK);
  }


  @GetMapping(value = "/email/{mail}")
  public ResponseEntity<ContactNameDto> getContactByEmail(@PathVariable String mail) {
    return new ResponseEntity<>(outlookContactsService.getContactByEmail(mail), HttpStatus.OK);
  }
}
