package com.africinvest.erp.controller.shareholding;

import com.africinvest.erp.dto.shareholding.AddNewOperationDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.SharePercentageExceeded;
import com.africinvest.erp.service.shareholding.IShareholdingEventService;
import com.africinvest.erp.service.shareholding.IShareholdingOperationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/shareholding/v2/operations")
public class ShareholdingOperationsController {

  private final IShareholdingEventService shareholdingEventService;
  private final IShareholdingOperationService shareholdingOperationService;

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<Void> addOperation(@PathVariable Long dealId,
      @RequestParam("entityType") String entityType,
      @RequestParam(name = "name", required = false) String name,
      @RequestBody AddNewOperationDto addNewOperationDto) {
    try {
      shareholdingOperationService.addOperation(dealId, addNewOperationDto,
          AfricinvestEntityEnumType.valueOf(entityType), name);
      return new ResponseEntity<>(HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException | SharePercentageExceeded ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (Exception ex) {
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @DeleteMapping(value = "{dealId}/{operationId}")
  public ResponseEntity<ShareholdingTableDto> deleteOperation(@PathVariable Long dealId,
      @PathVariable Long operationId, @RequestParam("entityType") String entityType,
      @RequestParam(name = "name", required = false) String name) {
    try {
      return new ResponseEntity<>(
          shareholdingEventService.deleteEvent(dealId, operationId,
              AfricinvestEntityEnumType.valueOf(entityType), name),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

}
