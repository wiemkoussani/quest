package com.africinvest.erp.controller.deal;

import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.TreeMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process")
public class DealProcessController {

  private final IDealProcessService dealProcessService;


  @PostMapping(value = "/fields/{dealId}/validation")
  public ResponseEntity<Map<String, Boolean>> getObligatoryFieldValidation(
      @PathVariable Long dealId,
      @RequestParam(name = "requestedStatus", required = true) DealStatusEnum requestedStatus) {
    try {
      Map<String, Boolean> response = new TreeMap<>();
      response.put("isValidated",
          dealProcessService.obligatoryFieldsValidation(dealId, requestedStatus));
      return new ResponseEntity<>(response, HttpStatus.OK);

    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
