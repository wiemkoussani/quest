package com.africinvest.erp.controller.process;

import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/tasks/task-form-deal")
public class ProcessTasksCustomFieldsController {

  private final ISubmittedFormService submittedFormService;


  @GetMapping(value = "/custom-key-figures/{validationTaskId}")
  public ResponseEntity<SubmittedFormDto> getSubmittedCustomKeyFiguresByValidationTaskId(
      @PathVariable Long validationTaskId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomKeyFiguresByValidationTaskId(validationTaskId),
        HttpStatus.OK
    );
  }

  @GetMapping(value = "/custom-valuation-at-entry/{validationTaskId}")
  public ResponseEntity<SubmittedFormDto> getSubmittedCustomValuationAtEntryByValidationTaskId(
      @PathVariable Long validationTaskId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomValuationAtEntryByValidationTaskId(validationTaskId),
        HttpStatus.OK
    );
  }

  @GetMapping(value = "/custom-deal-info/{validationTaskId}")
  public ResponseEntity<SubmittedFormDto> getSubmittedCustomDealInfoByValidationTaskId(
      @PathVariable Long validationTaskId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomDealInfoByValidationTaskId(validationTaskId),
        HttpStatus.OK
    );
  }

  @GetMapping(value = "/custom-deal-overview/{validationTaskId}")
  public ResponseEntity<SubmittedFormDto> getSubmittedCustomDealOverviewByValidationTaskId(
      @PathVariable Long validationTaskId) {
    return new ResponseEntity<>(
        submittedFormService.getSubmittedCustomDealOverviewByValidationTaskId(validationTaskId),
        HttpStatus.OK
    );
  }
}
