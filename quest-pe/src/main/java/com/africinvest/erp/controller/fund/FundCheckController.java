package com.africinvest.erp.controller.fund;

import com.africinvest.erp.service.Fund.IFundCheckService;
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
@RequestMapping("/erp/funds/check")
public class FundCheckController {

  private final IFundCheckService fundCheckService;


  @GetMapping(value = "/exist/{fundId}")
  public ResponseEntity<Boolean> checkFundExistence(@PathVariable Long fundId) {
    return new ResponseEntity<>(fundCheckService.checkFundExistance(fundId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/owner")
  Map<String, Boolean> checkFundOwner(@RequestBody Long fundId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("isFundOwner", fundCheckService.isFundOwnerUpdatable(fundId));
    return map;
  }

  @PostMapping(value = "/update-operation-access")
  Map<String, Boolean> checkUpdateOperationAccessForCurrentUser(@RequestBody Long fundId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("hasUpdateOperationAccess",
        fundCheckService.checkUpdateOperationAccessForCurrentUser(fundId));
    return map;
  }

  @PostMapping(value = "/shortname-exist")
  public ResponseEntity<Map<String, Boolean>> checkShortNameExistence(
      @RequestBody(required = true) String companyShortName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", fundCheckService.checkShortNameExistence(companyShortName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/name-exist")
  public ResponseEntity<Map<String, Boolean>> checkNameExistence(
      @RequestBody(required = true) String name) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", fundCheckService.checkNameExistence(name));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }
}
