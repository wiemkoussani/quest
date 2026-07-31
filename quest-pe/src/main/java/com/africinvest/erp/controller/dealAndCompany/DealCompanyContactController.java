package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.ICompanyContactService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/deal-companies/contacts")
public class DealCompanyContactController {


  private final ICompanyContactService companyContactService;

  public DealCompanyContactController(ICompanyContactService companyContactService) {
    this.companyContactService = companyContactService;
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<ResultListWrapper<ContactGridDto>> getCompanyContacts(
      @PathVariable Long dealId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    try {
      return new ResponseEntity<>(
          companyContactService.getContactsByEntity(dealId, pageNumber, itemPerPage, true),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
