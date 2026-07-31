package com.africinvest.erp.controller.company;

import com.africinvest.erp.service.Company.ICompanyCheckService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/check")
public class CompanyCheckController {

  private final ICompanyCheckService companyCheckService;


  @GetMapping("/is-investor-or-sicar-type")
  public ResponseEntity<Map<String, Boolean>> checkIsInvestorOrSicarType(
      @RequestParam(name = "companyShortName") String companyShortName,
      @RequestParam(name = "companyName") String companyName
  ) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", companyCheckService.checkIsInvestorOrSicarType(companyShortName, companyName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/shortname-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyShortNameExistence(
      @RequestBody(required = true) String companyShortName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", companyCheckService.checkShortNameExistence(companyShortName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/name-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyNameExistence(
      @RequestBody(required = true) String companyName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", companyCheckService.checkNameExistence(companyName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/shortname-or-name-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyShortNameOrNameExistence(
      @RequestBody(required = true) Object companyNameShortName) {
    return new ResponseEntity<>(
        companyCheckService.checkNameOrShortNameExistence(companyNameShortName), HttpStatus.OK);
  }


  @PostMapping(value = "/update-operation-access")
  Map<String, Boolean> checkUpdateOperationAccess(@RequestBody Long companyId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("hasUpdateOperationAccess",
        companyCheckService.checkUpdateOperationAccessForCurrentUser(companyId));
    return map;
  }

  @PostMapping(value = "/owner")
  Map<String, Boolean> isCompanyOwnerUpdatable(@RequestBody Long companyId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("canUpdateOwner", companyCheckService.checkOwner(companyId));
    return map;
  }

  @PostMapping(value = "/company-id-existence")
  public ResponseEntity<Map<String, Boolean>> checkCompanyIdExistence(
      @RequestBody String companyId) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", companyCheckService.checkCompanyIdExistence(companyId));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }
}
