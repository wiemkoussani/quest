package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.service.Deliverables.ISpreadsheetService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/spreadsheets")
public class SpreadsheetController {

  private final ISpreadsheetService spreadsheetService;


  @PostMapping(value = "/companies/{companyId}/identifiers")
  public ResponseEntity<Boolean> addSpreadsheetIdentifier(@PathVariable Long companyId,
      @RequestParam(name = "category") String category,
      @RequestBody Period identifier) {
    try {
      boolean unhideExecuted = spreadsheetService.addIdentifier(companyId, category, identifier);
      return new ResponseEntity<>(unhideExecuted, HttpStatus.OK);
    } catch (IllegalArgumentException ex) {
      return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
    } catch (CompanyNotFoundException e) {
      return new ResponseEntity<>(false, HttpStatus.BAD_REQUEST);
    }

  }

  @PutMapping(value = "/companies/{companyId}/identifiers")
  public ResponseEntity<Void> addSpreadsheetIdentifier(@PathVariable Long companyId,
      @RequestParam(name = "category") String category,
      @RequestParam(name = "oldIdentifier") String oldIdentifier,
      @RequestBody Period identifier) {
    try {
      spreadsheetService.updateIdentifier(companyId, category, identifier, oldIdentifier);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (IllegalArgumentException ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }

  }


  @GetMapping(value = "/companies/{companyId}/identifiers")
  public ResponseEntity<List<String>> getSpreadsheetIdentifiersByCompanyAndCategory(
      @PathVariable Long companyId,
      @RequestParam(name = "category") String category) {
    return new ResponseEntity<>(
        spreadsheetService.getSpreadsheetIdentifiersByCompanyAndCategoryOpt(companyId, category, QuestAppTypeEnum.ERP)
            .stream().map(Period::getIdentifier).toList(), HttpStatus.OK);
  }

  @GetMapping(value = "/companies/{companyId}/disabled-identifiers")
  public ResponseEntity<Boolean> isIdentifierDisabled(
      @PathVariable Long companyId,
      @RequestParam String identifier,
      @RequestParam String category) {

    boolean isDisabled = spreadsheetService.isDisabledIdentifier(category, companyId, identifier);
    return ResponseEntity.ok(isDisabled);
  }

}
