package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.checklist.ChecklistDataDto;
import com.africinvest.erp.dto.task.DynamicMoreInformationRequestDto;
import com.africinvest.erp.dto.task.DynamicValidationRequestDto;
import com.africinvest.erp.dto.workflow.SMRResponseDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDynamicDealLifeCycleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/status")
public class DealStatusRequestController {

  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;


  @GetMapping(value = "/validation-requests")
  public ResponseEntity<List<DynamicValidationRequestDto>> getDynamicValidationRequestListByUser() {
    try {
      List<DynamicValidationRequestDto> dynamicValidationRequestDtoList = dynamicDealLifeCycleService
          .getDynamicValidationRequestListByUser();
      return new ResponseEntity<>(dynamicValidationRequestDtoList, HttpStatus.OK);
    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @PostMapping(value = "/modification-requests/{dealId}/{requestedStatusId}")
  public ResponseEntity<?> submitStatusModificationRequest(@PathVariable Long dealId,
      @PathVariable Long requestedStatusId,
      @RequestBody(required = false) ChecklistDataDto checklistData) throws GlobalFundException {
    try {
      SMRResponseDto smrResponseDto = dynamicDealLifeCycleService.submitDynamicStatusModificationRequest(
          dealId,
          requestedStatusId, checklistData);
      return new ResponseEntity<>(smrResponseDto, HttpStatus.OK);
    } catch (DealNotFoundException | DealLifeCycleNotFoundException ex) {
      return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (RoleNotFoundException r) {
      return new ResponseEntity<>(r.getMessage(), HttpStatus.BAD_REQUEST);
    }
  }

  @GetMapping(value = "/requests/validate/{reqId}")
  public ResponseEntity<?> validateRequest(@PathVariable Long reqId) {
    try {
      dynamicDealLifeCycleService.validateRequest(reqId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    } catch (OperationNotAuthorizedException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (UserNotFoundException | ValidationRequestNotFoundException |
             DealLifeCycleNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (RoleNotFoundException r) {
      return new ResponseEntity<>(r.getMessage(), HttpStatus.BAD_REQUEST);
    }
  }

  @PostMapping(value = "/requests/reject/{reqId}")
  public ResponseEntity<Void> rejectRequest(@PathVariable Long reqId, @RequestBody String message) {
    try {
      dynamicDealLifeCycleService.rejectRequest(reqId, message);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (ValidationRequestNotFoundException | UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    } catch (OperationNotAuthorizedException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @PostMapping(value = "/validation-request/more-information-request/{validationId}")
  public ResponseEntity<Void> postMoreInformationRequest(@PathVariable Long validationId,
      @RequestBody String text,
      @RequestParam(name = "mirId", required = false) Long mirId) {
    try {
      dynamicDealLifeCycleService.submitDynamicMoreInformationRequest(validationId, mirId, text);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (ValidationRequestNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/more-information-requests")
  public ResponseEntity<List<DynamicMoreInformationRequestDto>> getDynamicMoreInformationRequests() {
    try {
      List<DynamicMoreInformationRequestDto> miReqs = dynamicDealLifeCycleService
          .getDynamicMoreInformationRequestByConcerned();
      return new ResponseEntity<>(miReqs, HttpStatus.OK);
    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @PostMapping(value = "/more-information-requests/{requestId}")
  public ResponseEntity<Void> answerToMoreInformationRequest(@PathVariable Long requestId,
      @RequestBody String text) {
    try {
      dynamicDealLifeCycleService.answerToInformationRequest(requestId, text);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (MoreInformationRequestNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
