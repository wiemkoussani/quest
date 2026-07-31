package com.africinvest.erp.controller.spv;

import com.africinvest.erp.service.spv.ISPVCheckService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/spv/check")
public class SPVCheckController {

  private final ISPVCheckService spvCheckService;


  @PostMapping(value = "/shortname-existence")
  public ResponseEntity<Map<String, Boolean>> checkShortNameExistence(
      @RequestBody(required = true) String shortName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", spvCheckService.checkShortNameExistence(shortName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

  @PostMapping(value = "/legal-name-existence")
  public ResponseEntity<Map<String, Boolean>> checkLegalNameExistence(
      @RequestBody(required = true) String legalName) {
    Map<String, Boolean> map = new HashMap<>();
    map.put("result", spvCheckService.checkLegalNameExistence(legalName));
    return new ResponseEntity<>(map, HttpStatus.OK);
  }

}
