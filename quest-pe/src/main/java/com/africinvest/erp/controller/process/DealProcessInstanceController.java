package com.africinvest.erp.controller.process;

import com.africinvest.erp.service.process.IDealProcessInstanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/process/instances/deals")
public class DealProcessInstanceController {

  private final IDealProcessInstanceService dealProcessInstanceService;

  @GetMapping(value = "/{id}")
  public ResponseEntity<?> getProcessInstanceListByDealId(@PathVariable Long id) {
    return new ResponseEntity<>(
        dealProcessInstanceService.getProcessInstanceListByDealId(id, null), HttpStatus.CREATED);
  }

  @GetMapping(value = "/{id}/revision/{revisionId}")
  public ResponseEntity<?> getProcessInstanceListByDealIdAtSpecificRevision(@PathVariable Long id,
                                                                            @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        dealProcessInstanceService.getProcessInstanceListByDealId(id, revisionId), HttpStatus.CREATED);
  }

  @GetMapping(value = "/{id}/planned")
  public ResponseEntity<?> getPlannedProcessInstanceListByDealId(@PathVariable Long id) {
    return new ResponseEntity<>(
        dealProcessInstanceService.getPlannedProcessInstanceListByDealId(id), HttpStatus.CREATED);
  }
}
