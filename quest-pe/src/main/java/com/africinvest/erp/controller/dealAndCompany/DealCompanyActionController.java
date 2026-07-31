package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.fund.ActionDto;
import com.africinvest.erp.service.Company.ICompanyActionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/erp/deal-companies/actions")
public class DealCompanyActionController {

  private final ICompanyActionService companyActionService;

  public DealCompanyActionController(ICompanyActionService companyActionService) {
    this.companyActionService = companyActionService;
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<List<ActionDto>> getCompanyAction(@PathVariable Long dealId) {
    return new ResponseEntity<>(
          companyActionService.getActionsByEntity(dealId, null, true), HttpStatus.OK);

  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<List<ActionDto>> getCompanyActionAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
          companyActionService.getActionsByEntity(dealId, revisionId, true), HttpStatus.OK);
  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<ActionDto> saveCompanyAction(@PathVariable Long dealId,
                                                     @RequestBody ActionDto action) {

      return new ResponseEntity<>(
          companyActionService.saveActionByEntity(dealId, action, true), HttpStatus.OK);

  }
}
