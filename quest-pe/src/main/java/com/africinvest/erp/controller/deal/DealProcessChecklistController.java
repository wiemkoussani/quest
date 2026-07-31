package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.checklist.*;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealLifeCycleService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/checklists")
public class DealProcessChecklistController {

  private final IDealLifeCycleService dealLifeCycleService;


  @PostMapping(value = "/disbursement/{dealId}")
  public ResponseEntity<Void> postSigningCheckList(@PathVariable Long dealId,
      @RequestBody DisbursementCheckListDto disbursementCheckList, Principal principal) {
    try {
      dealLifeCycleService.submitDisbursementCheckList(dealId, DealStatusEnum.IN_PORTFOLIO,
          disbursementCheckList,
          principal);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException | UserNotFoundException | DealTeamNotDefinedException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    } catch (StatusNotPermittedException e) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

  @GetMapping(value = "/disbursement/{checkListId}")
  public ResponseEntity<DisbursementCheckListDto> getDisbursementCheckList(
      @PathVariable Long checkListId) {
    try {
      return new ResponseEntity<>(
          dealLifeCycleService.getDisbursementCheckList(checkListId), HttpStatus.OK);
    } catch (CheckListNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/exit/{checkListId}")
  public ResponseEntity<ExitCheckListDto> getExitCheckList(@PathVariable Long checkListId) {
    try {
      return new ResponseEntity<>(
          dealLifeCycleService.getExitCheckList(checkListId),
          HttpStatus.OK);
    } catch (CheckListNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/exit/{dealId}")
  public ResponseEntity<Void> postExitCheckList(@PathVariable Long dealId,
      @RequestBody ExitCheckListDto exitCheckList, Principal principal) {
    try {

      dealLifeCycleService.submitExitCheckList(dealId, DealStatusEnum.EXITED, exitCheckList,
          principal);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (StatusNotPermittedException | DealTeamNotDefinedException e) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

  /********************************************************/
  @GetMapping(value = "/compliance/{checkListId}")
  public ResponseEntity<ComplianceCheckListDto> getComplianceCheckList(
      @PathVariable Long checkListId) {
    try {
      return new ResponseEntity<>(
          dealLifeCycleService.getComplianceCheckList(checkListId),
          HttpStatus.OK);
    } catch (CheckListNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/compliance/{dealId}")
  public ResponseEntity<Void> postComplianceCheckList(@PathVariable Long dealId,
      @RequestBody ComplianceCheckListDto complianceCheckList, Principal principal) {
    try {

      dealLifeCycleService.submitComplianceCheckList(dealId, DealStatusEnum.SCREENING_COMMITTEE,
          complianceCheckList, principal);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (StatusNotPermittedException | DealTeamNotDefinedException e) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

  @GetMapping(value = "/signing/{checkListId}")
  public ResponseEntity<SigingCheckListDto> getSigingCheckList(@PathVariable Long checkListId) {
    try {
      return new ResponseEntity<>(
          dealLifeCycleService.getSigingCheckList(checkListId),
          HttpStatus.OK);
    } catch (CheckListNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/signing/{dealId}")
  public ResponseEntity<Void> postSigningCheckList(@PathVariable Long dealId,
      @RequestBody SigingCheckListDto sigingCheckList, Principal principal) {
    try {
      dealLifeCycleService.submitSigingCheckList(dealId, DealStatusEnum.SIGNING, sigingCheckList,
          principal);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);

    } catch (UserNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    } catch (StatusNotPermittedException | DealTeamNotDefinedException e) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }


  @GetMapping(value = "/parameters/{dealId}")
  public ResponseEntity<CheckListParametersDto> getCheckListParameters(@PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          dealLifeCycleService.getCheckListParameters(dealId),
          HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/parameters/request/{requestId}")
  public ResponseEntity<CheckListParametersDto> getCheckListParametersByRequestId(
      @PathVariable Long requestId) {
    try {
      return new ResponseEntity<>(
          dealLifeCycleService.getCheckListParametersByRequestId(requestId), HttpStatus.OK);
    } catch (ValidationRequestNotFoundException | DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
