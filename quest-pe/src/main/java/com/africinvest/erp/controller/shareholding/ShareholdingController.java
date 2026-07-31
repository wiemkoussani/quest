package com.africinvest.erp.controller.shareholding;

import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.shareholding.IShareholdingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/shareholding/v2")
public class ShareholdingController {


  private final IShareholdingService shareholdingService;


  @GetMapping(value = "/{dealId}")
  public ResponseEntity<ShareholdingTableDto> getShareholding(@PathVariable Long dealId,
      @RequestParam("entityType") String entityType,
      @RequestParam(name = "name", required = false) String name,
      @RequestParam(name = "isLastEventOnly", required = false, defaultValue = "false") boolean isLastEventOnly) {
    try {
      return new ResponseEntity<>(shareholdingService.getEntityShareholding(dealId, null,
          AfricinvestEntityEnumType.valueOf(entityType), isLastEventOnly, name), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<ShareholdingTableDto> getShareholdingAtSpecificRevision(
      @PathVariable Long dealId,
      @PathVariable Integer revisionId,
      @RequestParam("entityType") String entityType,
      @RequestParam(name = "name", required = false) String name,
      @RequestParam(name = "isLastEventOnly", required = false, defaultValue = "false") boolean isLastEventOnly) {
    try {
      return new ResponseEntity<>(shareholdingService.getEntityShareholding(dealId, revisionId,
          AfricinvestEntityEnumType.valueOf(entityType), isLastEventOnly, name), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @GetMapping(value = "/{dealId}/{eventId}")
  public ResponseEntity<ShareholdingTableDto> getShareholdingByEvent(@PathVariable Long dealId,
      @RequestParam("entityType") String entityType,
      @RequestParam(name = "name", required = false) String name,
      @PathVariable Long eventId
  ) {
    try {
      return new ResponseEntity<>(shareholdingService.getEntityShareholding(dealId,
          AfricinvestEntityEnumType.valueOf(entityType), eventId, name), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}

