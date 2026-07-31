package com.africinvest.erp.controller.deal;

import com.africinvest.erp.enumerations.RequestInformationType;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.Deal.IDealProcessRequestService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/requests")
public class DealProcessRequestController {

  private final IDealProcessRequestService dealProcessRequestService;


  @GetMapping(value = "/validate/{reqId}")
  public ResponseEntity<Void> validateRequest(@PathVariable Long reqId, Principal principal) {
    try {
      dealProcessRequestService.validateRequest(reqId, principal);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (ValidationRequestNotFoundException | UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    } catch (OperationNotAuthorizedException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }


  @PostMapping(value = "/reject/{reqId}")
  public ResponseEntity<Void> rejectRequest(@PathVariable Long reqId, @RequestBody String message,
      Principal principal) {
    try {
      dealProcessRequestService.rejectRequest(reqId, message, principal);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (ValidationRequestNotFoundException | UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    } catch (OperationNotAuthorizedException e) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
  }

  @PostMapping(value = "/archive/{reqId}")
  public ResponseEntity<Void> archive(@PathVariable Long reqId,
      @RequestParam(name = "changeToCurrentTasks", required = false) Boolean changeToCurrentTasks,
      @RequestParam(name = "requestType", required = false) RequestInformationType requestInformationType) {
    try {
      dealProcessRequestService.archiveValidationRequestAndMoreInformationRequest(reqId,
          requestInformationType,
          changeToCurrentTasks);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (MoreInformationRequestNotFoundException | ValidationRequestNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

  }

  @GetMapping(value = "/archives-size")
  public ResponseEntity<Long> getCurrentTasks(Principal principal) {
    try {
      Long size = dealProcessRequestService.getCurrentTasks(principal);
      return new ResponseEntity<>(size, HttpStatus.OK);
    } catch (UserNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
