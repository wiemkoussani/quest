package com.africinvest.erp.controller.shareholding;

import com.africinvest.erp.dto.shareholding.CapTableDTO;
import com.africinvest.erp.dto.shareholding.CapTableInfoDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.shareholding.IShareholdingCapTableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/shareholding/cap-tables/v2")
public class ShareholdingCapTableController {

  private final IShareholdingCapTableService shareholdingCapTableService;

  @GetMapping(value = "/info/{dealId}")
  public ResponseEntity<Object> getCaptableInfoNames(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(shareholdingCapTableService.getEntityCapTableInfosNames(dealId, null),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/info/{dealId}/revision/{revisionId}")
  public ResponseEntity<Object> getCaptableInfoNamesAtSpecificRevision(@PathVariable Long dealId,
      @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(
          shareholdingCapTableService.getEntityCapTableInfosNames(dealId, revisionId),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<CapTableDTO> getCapTable(@PathVariable Long dealId,
      @RequestParam("name") String name) {
    try {
      return new ResponseEntity<>(shareholdingCapTableService.getCapTable(dealId, name),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/info/{dealId}")
  public ResponseEntity<Void> addCaptableInfoName(@PathVariable Long dealId,
      @RequestBody CapTableInfoDto addCapTableInfoReq) {
    try {
      shareholdingCapTableService.saveCapTableInfo(dealId, addCapTableInfoReq);
      return new ResponseEntity<>(HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @DeleteMapping(value = "/info/{dealId}")
  public ResponseEntity<Object> deleteCaptableInfo(@PathVariable Long dealId,
      @RequestParam("name") String name) {
    try {
      return new ResponseEntity<>(shareholdingCapTableService.deleteCapTableInfo(dealId, name),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
