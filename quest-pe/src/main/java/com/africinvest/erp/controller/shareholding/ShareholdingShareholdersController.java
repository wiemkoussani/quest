package com.africinvest.erp.controller.shareholding;

import com.africinvest.erp.dto.shareholding.AddNewShareholderDto;
import com.africinvest.erp.dto.shareholding.ShareholdingTableDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.ShareholderAlreadyExistException;
import com.africinvest.erp.service.shareholding.IShareholdingShareholdersService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/shareholding/v2/shareholders")
public class ShareholdingShareholdersController {

  private final IShareholdingShareholdersService shareholdingShareholdersService;

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<Void> addShareholder(@PathVariable Long dealId,
                                             @RequestParam("entityType") String entityType, @RequestParam("name") String name,
                                             @RequestBody AddNewShareholderDto addNewShareholderReq) {
    try {
      shareholdingShareholdersService.saveShareholder(dealId, addNewShareholderReq,
          AfricinvestEntityEnumType.valueOf(entityType), name);
      return new ResponseEntity<>(HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (ShareholderAlreadyExistException ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @DeleteMapping(value = "{dealId}/{shareholderId}")
  public ResponseEntity<ShareholdingTableDto> deleteShareholder(@PathVariable Long dealId,
                                                                @PathVariable Long shareholderId, @RequestParam("entityType") String entityType,
                                                                @RequestParam(name = "name", required = false) String name) {
    try {
      return new ResponseEntity<>(shareholdingShareholdersService.deleteShareholder(dealId, shareholderId,
          AfricinvestEntityEnumType.valueOf(entityType), name), HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
