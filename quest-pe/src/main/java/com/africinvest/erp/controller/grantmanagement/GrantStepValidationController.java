package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.dto.grantmanagement.GrantTaskDto;
import com.africinvest.erp.service.grantmanagement.IGrantOrderGenerationService;
import com.africinvest.erp.service.grantmanagement.process.IDocumentsValidationService;
import com.africinvest.erp.service.grantmanagement.process.IGrantStepValidationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/grant/validation")
public class GrantStepValidationController {

  private final IDocumentsValidationService documentsValidationService;
  private final IGrantStepValidationService stepValidationService;
  private final IGrantOrderGenerationService orderGenerationService;

  @PostMapping(value = "/document-validation")
  public ResponseEntity<GrantTaskDto> submitDocumentValidation(
      @RequestBody GrantTaskDto grantTaskDto,
      @RequestParam(name = "stepId") Long stepId,
      @RequestParam(name = "comment", required = false, defaultValue = "") String comment,
      @RequestParam(name = "rejectionReason", required = false, defaultValue = "") String rejectionReason
  ) {
    return new ResponseEntity<>(
        documentsValidationService.saveDocumentsValidation(grantTaskDto, stepId, comment, rejectionReason)
        , HttpStatus.OK);
  }

  @PostMapping(value = "/step-validation")
  public ResponseEntity<GrantTaskDto> submitStepValidation(
      @RequestBody GrantTaskDto grantTaskDto,
      @RequestParam(name = "stepId") Long stepId,
      @RequestParam(name = "comment", required = false, defaultValue = "") String comment,
      @RequestParam(name = "rejectionReason", required = false, defaultValue = "") String rejectionReason
  ) {
    return new ResponseEntity<>(
        stepValidationService.saveGrantStepValidation(grantTaskDto, stepId, comment, rejectionReason)
        , HttpStatus.OK);
  }

  @PostMapping(value = "/order-generation")
  public ResponseEntity<GrantTaskDto> submitOrderGeneration(
      @RequestBody GrantTaskDto grantTaskDto,
      @RequestParam(name = "stepId") Long stepId
  ) {
    return new ResponseEntity<>(
        orderGenerationService.saveGrantOrderGeneration(grantTaskDto, stepId)
        , HttpStatus.OK);
  }

  @PostMapping(value = "/upload-document-task")
  public ResponseEntity<GrantTaskDto> validateUploadDocumentTask(
      @RequestBody String requestStatus,
      @RequestParam(name = "grantId") Long grantId,
      @RequestParam(name = "taskId") Long taskId,
      @RequestParam(name = "stepId") Long stepId,
      @RequestParam(name = "documentIds") List<Long> documentIds
  ) {
    return new ResponseEntity<>(
        stepValidationService.validateUploadDocumentTask(requestStatus, grantId, taskId, stepId, documentIds)
        , HttpStatus.OK);
  }
}
