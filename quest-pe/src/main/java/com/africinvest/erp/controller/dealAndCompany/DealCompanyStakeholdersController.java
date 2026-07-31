package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.deal.StakeholderDto;
import com.africinvest.erp.dto.deal.StakeholdersByRoleDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.dealAndCompany.IDealCompanyStakeholdersService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/deal-companies/stakeholders")
public class DealCompanyStakeholdersController {

  private final IDealCompanyStakeholdersService dealCompanyStakeholdersService;

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<List<StakeholdersByRoleDto>> getDealStakeholders(
      @PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          dealCompanyStakeholdersService.getDealStakeholders(dealId, null), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<List<StakeholdersByRoleDto>> getDealStakeholdersAtSpecificRevision(
      @PathVariable Long dealId, @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(
          dealCompanyStakeholdersService.getDealStakeholders(dealId, revisionId), HttpStatus.OK);
    } catch (DealNotFoundException e) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @DeleteMapping(value = "/{stakeholderId}/{dealId}")
  public void deleteDealStakeholder(@PathVariable Long stakeholderId, @PathVariable Long dealId) {
    dealCompanyStakeholdersService.removeStakeholder(stakeholderId, dealId);
  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<StakeholderDto> saveDealStakeholder(
      @PathVariable Long dealId, @RequestBody StakeholderDto dto) {
    try {
      return new ResponseEntity<>(
          dealCompanyStakeholdersService.saveDealStakeholder(dealId, dto), HttpStatus.CREATED);
    } catch (DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
