package com.africinvest.erp.controller.deal;

import com.africinvest.erp.dto.deal.StakeholderDto;
import com.africinvest.erp.service.Deal.IDealStakeholderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deals/deal-stakeholders")
public class DealStakeholderController {

  private final IDealStakeholderService deleteDealStakeholder;


  @DeleteMapping(value = "/{stakeholderId}/{dealId}")
  public void deleteDealStakeholder(@PathVariable Long stakeholderId, @PathVariable Long dealId) {
    deleteDealStakeholder.deleteDealStakeholder(stakeholderId, dealId);
  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<StakeholderDto> saveDealStakeholder(@PathVariable Long dealId,
      @RequestBody StakeholderDto stakeholderDto) {
    return new ResponseEntity<>(
        deleteDealStakeholder.saveDealStakeholder(dealId, stakeholderDto), HttpStatus.OK);
  }
}
