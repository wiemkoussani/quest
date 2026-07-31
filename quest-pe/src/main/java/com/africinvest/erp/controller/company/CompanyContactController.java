package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.ICompanyContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/contacts")
public class CompanyContactController {

  private final ICompanyContactService companyContactService;


  @GetMapping(value = "/{companyId}")
  public ResponseEntity<ResultListWrapper<ContactGridDto>> getCompanyContacts(
      @PathVariable Long companyId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    try {
      return new ResponseEntity<>(
          companyContactService.getContactsByEntity(companyId, pageNumber, itemPerPage),
          HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @DeleteMapping(value = "/{companyId}/{contactId}")
  public void removeCompanyContacts(@PathVariable Long companyId, @PathVariable Long contactId) {
    companyContactService.removeContact(companyId, contactId);
  }
}
