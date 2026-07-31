package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.DealWorkfowDetailsDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Deal.IDealWorkflowService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-workflows")
public class DealWorkflowController {

  private final IDealWorkflowService dealWorkflowService;


  @GetMapping(value = "/details/{dealId}")
  public ResponseEntity<List<DealWorkfowDetailsDto>> getDealWorkflowDetails(
      @RequestParam(name = "validated", required = false, defaultValue = "false") boolean validated,
      @PathVariable Long dealId) {
    try {
      ResponseEntity<List<DealWorkfowDetailsDto>> workflowDetails;
      workflowDetails = new ResponseEntity<>(
          dealWorkflowService.getDealWorkflowDetails(dealId, validated), HttpStatus.OK);
      return workflowDetails;
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }


}
