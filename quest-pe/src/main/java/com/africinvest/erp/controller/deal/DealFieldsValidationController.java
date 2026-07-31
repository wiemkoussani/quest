package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.commons.ChangingStatusFieldsDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealFieldsValidationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deals/fields-to-validate")
public class DealFieldsValidationController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IDealFieldsValidationService dealFieldsValidationService;

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<ChangingStatusFieldsDto> getFieldToValidate(@PathVariable Long dealId)
      throws DealNotFoundException {
    ResponseEntity<ChangingStatusFieldsDto> response;
    response = new ResponseEntity<>(
        dealFieldsValidationService.getFieldValidationToChangeDealStatus(dealId), HttpStatus.OK);
    return response;
  }


  @PostMapping()
  @ResponseStatus(value = HttpStatus.OK)
  public @ResponseBody void saveFieldToValidate(@RequestBody ChangingStatusFieldsDto fields) {
    try {
      dealFieldsValidationService.saveFieldToChangeDealStatus(fields);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
    }
  }
}
