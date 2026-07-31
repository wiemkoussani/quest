package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.team.OtherTeamDto;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealProcessStatusService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/status")
public class DealProcessStatusController {

  private final IDealProcessStatusService dealProcessStatusService;


  @PostMapping(value = "/modification-requests/{dealId}")
  public ResponseEntity<Void> postStatusModificationRequest(@PathVariable Long dealId,
      @RequestParam(name = "requestedStatus", required = true) DealStatusEnum requestedStatus,
      @RequestParam(required = false) String reasonOfRejection, Principal principal) {

    try {
      dealProcessStatusService.submitStatusModificationRequest(dealId, requestedStatus,
          reasonOfRejection, principal);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (StatusNotPermittedException | DealTeamNotDefinedException e) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }

  }

  @PostMapping(value = "/pause-current/{dealId}")
  public ResponseEntity<Void> pauseProcess(@PathVariable Long dealId,
      @RequestParam(required = false) String reasonOfRejection,
      @RequestBody(required = false) List<OtherTeamDto> teams) {
    try {
      dealProcessStatusService.goToAndBackFromOnHoldStatus(dealId, true, reasonOfRejection, teams);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

  @PostMapping(value = "/dead-current/{dealId}")
  public ResponseEntity<Void> deadProcess(@PathVariable Long dealId,
      @RequestBody(required = false) List<OtherTeamDto> teams,
      @RequestParam(required = false) String reasonOfRejection) {
    try {
      dealProcessStatusService.goToAndBackFromDeadStatus(dealId, true, reasonOfRejection, teams);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

  @PostMapping(value = "/go-back-to-current/{dealId}")
  public ResponseEntity<Void> goBackToProcessCurrentStatus(@PathVariable Long dealId) {
    try {
      dealProcessStatusService.goToAndBackFromOnHoldStatus(dealId, false, null, null);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

  @PostMapping(value = "/exit-dead/{dealId}")
  public ResponseEntity<Void> exitDeadStatus(@PathVariable Long dealId) {
    try {
      dealProcessStatusService.exitDeadStatus(dealId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (OperationNotPermittedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }
}
