package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.company.ExitOutlookDto;
import com.africinvest.erp.dto.deal.ExitTermDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IExitOutlookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-exit")
public class DealExitController {

  private final IExitOutlookService exitService;


  @PostMapping(value = "/{dealId}/exit-outlook")
  public ResponseEntity<ExitOutlookDto> postExitOutlook(@PathVariable Long dealId,
      @RequestBody ExitOutlookDto exit) {

    try {
      return new ResponseEntity<>(
          exitService.saveExitOutlook(dealId, exit),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @GetMapping(value = "/{dealId}/exit-outlook")
  public ResponseEntity<ExitOutlookDto> getExitOutlook(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(exitService.getExitOutlook(dealId, null),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/exit-outlook/revision/{revisionId}")
  public ResponseEntity<ExitOutlookDto> getExitOutlookAtSpecificRevision(@PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(exitService.getExitOutlook(dealId, revisionId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @PostMapping(value = "/{dealId}/exit-term")
  public ResponseEntity<ExitTermDto> postExitTerm(@PathVariable Long dealId,
      @RequestBody ExitTermDto exit) {

    try {
      return new ResponseEntity<>(exitService.saveExitTerm(dealId, exit),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/exit-term")
  public ResponseEntity<ExitTermDto> getExitTerm(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(exitService.getExitTerm(dealId), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
