package com.africinvest.erp.controller.investor;

import com.africinvest.erp.service.Investor.IInvestorCheckService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors/check")
public class InvestorCheckController {

  private final IInvestorCheckService investorCheckService;


  @PostMapping(value = "/update-operation-access")
  Map<String, Boolean> checkUpdateOperationAccessForCurrentUser(@RequestBody Long investorId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("hasUpdateOperationAccess",
        investorCheckService.checkUpdateOperationAccessForCurrentUser(investorId));
    return map;
  }

  @PostMapping(value = "/investor-owner")
  Map<String, Boolean> checkOwner(@RequestBody Long investorId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("isOwner", investorCheckService.isInvestorOwnerUpdatable(investorId));
    return map;
  }

  @Deprecated
  @PostMapping(value = "/shortname-existence")
  public ResponseEntity<Map<String, Boolean>> checkInvestorShortNameExistence(
      @RequestBody(required = true) String companyShortName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", investorCheckService.checkShortNameExistence(companyShortName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @Deprecated
  @PostMapping(value = "/institution-name-existence")
  public ResponseEntity<Map<String, Boolean>> checkInstitutionExistence(
      @RequestBody(required = true) String institutionName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", investorCheckService.checkInstitutionExistence(institutionName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/investor-name-existence")
  public ResponseEntity<Map<String, Boolean>> checkInvestorNameExistence(
      @RequestBody(required = true) String institutionName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", investorCheckService.checkInvestorNameExistence(institutionName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @GetMapping(value = "/investor-entity-existence/{entityId}")
  public ResponseEntity<Map<String, Boolean>> checkInstitutionEntityExistence(
      @PathVariable Long entityId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", investorCheckService.verifyInvestorEntityExistence(entityId));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @GetMapping(value = "/shareholding-vehicle-existence/{vehicleId}")
  public ResponseEntity<Map<String, Boolean>> verifyShareholdingVehicleExistence(
      @PathVariable Long vehicleId) {
    return new ResponseEntity<>(
        investorCheckService.verifyShareholdingVehicleExistence(vehicleId), HttpStatus.OK);
  }
}
