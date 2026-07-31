package com.africinvest.erp.controller.companyAndDealOpportunity;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.task.EvaluationOrRejectionTaskOpportunityDto;
import com.africinvest.erp.dto.task.TaskOpportunityDto;
import com.africinvest.erp.dto.task.TaskValidationHistoryDto;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.exception.taskOpportunity.TaskOpportunityAlreadyValidatedException;
import com.africinvest.erp.exception.taskOpportunity.TaskOpportunityNotFoundException;
import com.africinvest.erp.repository.dealAndCompanyOpportunity.DealOpportunityRepository;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ITaskOpportunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/tasks-opportunities")
public class TaskOpportunityController {


  private final ITaskOpportunityService taskOpportunityService;
  private final DealOpportunityRepository dealOpportunityRepository;

  @PostMapping(value = "/validate-opportunity")
  public ResponseEntity<Void> validateOpportunity(
      @RequestBody TaskOpportunityDto opportunity) {
    try {
      DealOpportunity dealOpportunity = dealOpportunityRepository.findById(opportunity.getDealDetails().getId()).orElse(null);
      if (dealOpportunity != null) {
        return validateOpportunity(opportunity, dealOpportunity);
      }
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

    } catch (WorkflowDefinitionIsNotComplete ex) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    } catch (GlobalFundException | WorkflowDefinitionNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      return new ResponseEntity<>(HttpStatus.CONFLICT);
    } catch (FundNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_ACCEPTABLE);
    }
  }

  private ResponseEntity<Void> validateOpportunity(TaskOpportunityDto opportunity, DealOpportunity dealOpportunity) throws GlobalFundException, IllegalStatementException, WorkflowDefinitionNotFoundException {
    taskOpportunityService.validateOpportunity(opportunity, dealOpportunity);
    dealOpportunityRepository.save(dealOpportunity);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @PostMapping(value = "/reject-opportunity")
  public ResponseEntity<Void> rejectOpportunity(@RequestBody EvaluationOrRejectionTaskOpportunityDto rejectionTaskOpportunityDto) {
    taskOpportunityService.rejectOpportunity(rejectionTaskOpportunityDto);
    return new ResponseEntity<>(HttpStatus.OK);

  }


  @PostMapping(value = "/send-evaluation")
  public ResponseEntity<Void> sendEvaluation(@RequestBody EvaluationOrRejectionTaskOpportunityDto evaluationTaskOpportunityDto) {
    try {
      taskOpportunityService.sendEvaluation(evaluationTaskOpportunityDto);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (TaskOpportunityNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (TaskOpportunityAlreadyValidatedException e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

  @GetMapping
  public ResponseEntity<ResultListWrapper<TaskValidationHistoryDto>> getTaskValidationHistory(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(taskOpportunityService.getTaskValidationHistory(page, itemPerPage), HttpStatus.OK);
  }
}
