package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.fund.ActionDto;
import com.africinvest.erp.service.Company.ICompanyActionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/actions")
public class CompanyActionController {

  private final ICompanyActionService companyActionService;


  @GetMapping(value = "/{companyId}")
  public ResponseEntity<List<ActionDto>> getCompanyAction(@PathVariable Long companyId) {
    ResponseEntity<List<ActionDto>> responseEntity = null;

    return new ResponseEntity<>(
            companyActionService.getActionsByEntity(companyId, null), HttpStatus.OK);

  }

  @GetMapping(value = "/{companyId}/revision/{revisionId}")
  public ResponseEntity<List<ActionDto>> getCompanyActionAtSpecificRevision(
      @PathVariable Long companyId,
      @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
          companyActionService.getActionsByEntity(companyId, revisionId), HttpStatus.OK);

  }


  @GetMapping(value = "/{companyId}/{revisionNumber}")
  public ResponseEntity<List<ActionDto>> getDeletedCompanyActions(@PathVariable Long companyId,
                                                                  @PathVariable Integer revisionNumber) {
    return new ResponseEntity<>(
          companyActionService.getDeletedActions(companyId, revisionNumber), HttpStatus.OK);
  }

  @PostMapping(value = "/{companyId}")
  public ResponseEntity<ActionDto> saveCompanyAction(@PathVariable Long companyId,
                                                     @RequestBody ActionDto action) {
    return new ResponseEntity<>(
          companyActionService.saveActionByEntity(companyId, action), HttpStatus.OK);

  }

  @DeleteMapping("/{actionId}")
  public void deleteActions(@PathVariable Long actionId) {
    companyActionService.deleteActions(actionId);
  }

}
