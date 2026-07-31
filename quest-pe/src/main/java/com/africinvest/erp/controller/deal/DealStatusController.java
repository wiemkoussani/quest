package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.checklist.CheckListParametersDto;
import com.africinvest.erp.enumerations.RequestInformationType;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.MoreInformationRequestNotFoundException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.exception.ValidationRequestNotFoundException;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/status")
public class DealStatusController {

  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;


  @GetMapping(value = "/checklists/parameters/{dealId}")
  public ResponseEntity<CheckListParametersDto> getCheckListParameters(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          dynamicDealLifeCycleService.getCheckListParameters(dealId), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


  @PostMapping(value = "/archives/{reqId}")
  public ResponseEntity<Void> archive(@PathVariable Long reqId,
                                      @RequestParam(name = "changeToCurrentTasks", required = false) Boolean changeToCurrentTasks,
                                      @RequestParam(name = "requestType", required = false) RequestInformationType requestInformationType) {
    try {
      dynamicDealLifeCycleService.archiveValidationRequestAndMoreInformationRequest(reqId,
          requestInformationType,
          changeToCurrentTasks);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (MoreInformationRequestNotFoundException | ValidationRequestNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/archives/requests-size")
  public ResponseEntity<Long> getCurrentTasks(Principal principal) {
    try {
      Long size = dynamicDealLifeCycleService.getCurrentTasks(principal);
      return new ResponseEntity<>(size, HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/deal-fund-need/check")
  public ResponseEntity<Boolean> checkDealFundNeed(@RequestBody Long dealId) {
    Boolean isRequired = dynamicDealLifeCycleService.checkDealFundNeed(dealId);
    return new ResponseEntity<>(isRequired, HttpStatus.OK);

  }

}
