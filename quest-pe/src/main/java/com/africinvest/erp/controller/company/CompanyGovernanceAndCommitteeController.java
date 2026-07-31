package com.africinvest.erp.controller.company;

import com.africinvest.erp.dto.committee.CommitteeMemberDto;
import com.africinvest.erp.dto.committee.GovernanceViewDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.ICompanyGovernanceAndCommitteeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/companies/committee-members")
public class CompanyGovernanceAndCommitteeController {

  private final ICompanyGovernanceAndCommitteeService companyGovernanceAndCommitteeService;


  @PostMapping(value = "/{companyId}")
  public ResponseEntity<CommitteeMemberDto> saveCompanyDealCommitteeMember(
      @PathVariable Long companyId, @RequestBody CommitteeMemberDto committeeMemberDto) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.saveCommitteeMemberByEntity(companyId,
              committeeMemberDto), HttpStatus.CREATED);
    } catch (CompanyNotFoundException | DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{companyId}/revision/{revisionId}")
  public ResponseEntity<GovernanceViewDto> getCompanyGovernanceCommittees(
      @PathVariable Long companyId, @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.getGovernanceCommitteeByEntity(companyId,
              revisionId),
          HttpStatus.OK);
    } catch (CompanyNotFoundException | DealNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }
}
