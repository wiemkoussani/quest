package com.africinvest.erp.controller.crm;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.*;
import com.africinvest.erp.dto.mailing.ContactMassMailDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.service.Crm.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("/erp/contacts")
public class ContactController {

  private final IContactService contactService;
  private final IContactInfoService contactInfoService;
  private final IContactChangeHandlerService contactChangeHandlerService;
  private final IContactSearchService contactSearchService;
  private final IContactSaveService contactSaveService;
  private final CompanyMapper companyMapper;

  @PostMapping("ids")
  public ResponseEntity<List<ContactNameDto>> getAllContacts(@RequestBody List<Long> ids) {
    return new ResponseEntity<>(contactSearchService.getContactsById(ids), HttpStatus.OK);
  }

  @PostMapping()
  @PreAuthorize(value = "hasPermission(#user,'AddContact')")
  public ResponseEntity<ContactDto> postContact(@Valid @RequestBody ContactDto contact)
      throws AfricinvestEntitySummaryNotFoundException {
    ResponseEntity<ContactDto> contactDto = null;
    if (contact != null) {
      List<ContactInfoDto> filteredList = contact.getInfos().stream()
          .filter(information -> information.getInfoType() == ContactInfoEnum.EMAIL)
          .collect(Collectors.toList());
      if (contact.getId() == null && contactInfoService.mailsAlreadyExists(filteredList)) {
        return new ResponseEntity<>(contact, HttpStatus.BAD_REQUEST);
      }
      contactDto = new ResponseEntity<>(contactSaveService.saveContact(contact), HttpStatus.CREATED);
    }
    return contactDto;
  }

  @PostMapping("/entity-main-contact/{entityId}")
  @PreAuthorize(value = "hasPermission(#user,'AddContact')")
  public ResponseEntity<List<AfricinvestEntityDto>> addContactToInvestorMainContacts(
      @PathVariable Long entityId,
      @Valid @RequestBody List<AfricinvestEntityDto> contacts
  ) throws AfricinvestEntitySummaryNotFoundException, CompanyNotFoundException, InvestorNotFoundException {

    ResponseEntity<List<AfricinvestEntityDto>> contactDto;
    if (contacts == null || contacts.size() == 0) {
      return new ResponseEntity<>(contacts, HttpStatus.BAD_REQUEST);
    }

    contactDto = new ResponseEntity<>(
        contactService.addContactToEntityMainContacts(contacts, entityId),
        HttpStatus.CREATED
    );

    return contactDto;
  }

  @PostMapping("/employee/{companyId}")
  @PreAuthorize(value = "hasPermission(#user,'AddContact')")
  public ResponseEntity<List<AfricinvestEntityDto>> setContactsEmployer(
      @PathVariable Long companyId, @Valid @RequestBody List<AfricinvestEntityDto> contacts)
      throws AfricinvestEntitySummaryNotFoundException, CompanyNotFoundException {

    ResponseEntity<List<AfricinvestEntityDto>> contactDto;
    if (contacts == null || contacts.size() == 0) {
      return new ResponseEntity<>(contacts, HttpStatus.BAD_REQUEST);
    }

    contactDto =
        new ResponseEntity<>(
            contactService.setContactsEmployer(contacts, companyId), HttpStatus.CREATED);

    return contactDto;
  }

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<ContactDto> getContact(@PathVariable Long id) {
    ResponseEntity<ContactDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      try {
        ContactDto contactDto = contactService.getContact(id, null);
        return new ResponseEntity<>(contactDto, HttpStatus.OK);
      } catch (ContactNotFoundException e) {
        return response;
      }
    }
    return response;
  }

  @GetMapping(value = "/overview/{id:^[0-9]*$}")
  public ResponseEntity<ContactOverviewDto> getContactOverview(@PathVariable Long id) {
    ResponseEntity<ContactOverviewDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      try {
        ContactOverviewDto contactOverviewDto = contactService.getContactOverview(id, null);
        return new ResponseEntity<>(contactOverviewDto, HttpStatus.OK);
      } catch (ContactNotFoundException e) {
        return response;
      }
    }
    return response;
  }

  @GetMapping(value = "/{id:^[0-9]*$}/revision/{revisionId}")
  public ResponseEntity<ContactDto> getContactAtSpecificRevision(@PathVariable Long id,
      @PathVariable Integer revisionId) {
    ResponseEntity<ContactDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      try {
        ContactDto contactDto = contactService.getContact(id, revisionId);
        return new ResponseEntity<>(contactDto, HttpStatus.OK);
      } catch (ContactNotFoundException e) {
        return response;
      }
    }
    return response;
  }

  @GetMapping(value = "/overview/{id:^[0-9]*$}/revision/{revisionId}")
  public ResponseEntity<ContactOverviewDto> getContactOverviewAtSpecificRevision(@PathVariable Long id,
      @PathVariable Integer revisionId) {
    ResponseEntity<ContactOverviewDto> response = new ResponseEntity<>(HttpStatus.NOT_FOUND);
    if (id != null) {
      try {
        ContactOverviewDto contactOverviewDto = contactService.getContactOverview(id, revisionId);
        return new ResponseEntity<>(contactOverviewDto, HttpStatus.OK);
      } catch (ContactNotFoundException e) {
        return response;
      }
    }
    return response;
  }

  @PostMapping(value = "/email")
  public ResponseEntity<ContactEmailDto> sendEmail(@Valid @RequestBody ContactEmailDto contact) {
    ResponseEntity<ContactEmailDto> contactDto = null;
    if (contact != null) {
      contactDto = new ResponseEntity<>(contactInfoService.sendEmail(contact), HttpStatus.CREATED);
    }
    return contactDto;
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ContactViewDto>> getContactPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ContactFilterDto filter) {

    return ResponseEntity.ok(contactSearchService.getContactPage(
        page, itemPerPage, sortField, order, groupByField, searchTerm, filter));
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<ContactGridDto>> getContactPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId") Integer revisionId,
      @RequestBody ContactFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        contactSearchService.getContactPageAtSpecificRevision(filter, pageRequest, null, revisionId), HttpStatus.OK);
  }

  @GetMapping(value = "/csv/{documentId}")
  public void addContactsFromCSVFile(@PathVariable Long documentId) {
    contactService.addContactsFromCSVFile(documentId);
  }

  @DeleteMapping(value = "/{contactId}")
  @PreAuthorize(value = "hasPermission(#user,'removeContact')")
  public void deleteContact(@PathVariable Long contactId) {
    contactService.deleteContact(contactId);
  }

  @PostMapping(value = "/{contactId}/follow")
  void manageContactFollowers(@PathVariable Long contactId, @RequestBody boolean follow) {
    contactChangeHandlerService.manageFollowers(contactId, follow);
  }

  @PostMapping(value = "/employed-by-investors")
  public ResponseEntity<Map<Long, List<ContactNameDto>>> getContactsEmployedByInvestors(
      @RequestBody List<AfricinvestEntityDto> investorIds) {
    return new ResponseEntity<>(
        contactSearchService.getContactsEmployedByInvestors(investorIds), HttpStatus.OK);
  }

  @GetMapping(value = "/employed-by-investors")
  public ResponseEntity<Map<Long, List<ContactNameDto>>> getAllContactsEmployedByInvestors() {
    return new ResponseEntity<>(contactSearchService.getAllContactsEmployedByInvestors(), HttpStatus.OK);
  }

  @PostMapping(value = "/main-info/{id}")
  public ResponseEntity<List<ContactInfoDto>> getMainInfos(@PathVariable Long id) {
    return new ResponseEntity<>(contactSearchService.getMainInfos(id), HttpStatus.OK);
  }

  @PostMapping(value = "/kyc")
  public ResponseEntity<KycContactDto> saveKycContact(@RequestBody KycContactDto kycContact) {
    return new ResponseEntity<>(contactService.saveKycContact(kycContact), HttpStatus.OK);
  }

  @PostMapping(value = "/mass-mail")
  public ResponseEntity<List<ContactMassMailDto>> getContactsForMassMailingById(
      @RequestBody List<Long> ids) {
    return new ResponseEntity<>(contactService.getContactsForMassMailById(ids), HttpStatus.OK);
  }

  @GetMapping(value = "/all-contacts-ids")
  public ResponseEntity<List<Long>> getAllContactsIds() {
    return new ResponseEntity<>(contactSearchService.getAllContactIds(), HttpStatus.OK);
  }

  @PostMapping(value = "/all-contacts-ids-by-filter")
  public ResponseEntity<List<Long>> getContactsIdsByFilter(@RequestBody ContactFilterDto filter) {
    return new ResponseEntity<>(contactSearchService.getAllContactIdsByFilter(filter), HttpStatus.OK);
  }
}
