package com.africinvest.erp.controller.dealAndCompany;

import com.africinvest.erp.dto.committee.CommitteeMemberDto;
import com.africinvest.erp.dto.committee.CommitteeMembershipDto;
import com.africinvest.erp.dto.committee.GovernanceViewDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Company.ICompanyGovernanceAndCommitteeService;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp/deal-companies/committee-members")
public class DealCompanyCommitteeMemberController {

  private final ICompanyGovernanceAndCommitteeService companyGovernanceAndCommitteeService;

  public DealCompanyCommitteeMemberController(
      ICompanyGovernanceAndCommitteeService companyGovernanceAndCommitteeService) {
    this.companyGovernanceAndCommitteeService = companyGovernanceAndCommitteeService;
  }

  @PostMapping(value = "/{dealId}")
  public ResponseEntity<CommitteeMemberDto> saveCompanyDealCommitteeMember(
      @PathVariable Long dealId, @RequestBody CommitteeMemberDto committeeMemberDto) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.saveCommitteeMemberByEntity(
              dealId, committeeMemberDto, true),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/{dealId}")
  public ResponseEntity<GovernanceViewDto> getCompanyGovernanceCommittees(
      @PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.getGovernanceCommitteeByEntity(dealId, null, true),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CommitteeMembershipDto>> getCompanyGovernanceCommittees(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "date") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights,
      @RequestParam(name = "ruleId", required = false, defaultValue = "") Long ruleId) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        companyGovernanceAndCommitteeService.getGovernanceCommitteePage(pageRequest, ruleId, applyAccessRights),
        HttpStatus.OK);

  }

  @GetMapping(value = "/{dealId}/revision/{revisionId}")
  public ResponseEntity<GovernanceViewDto> getCompanyGovernanceCommitteesAtSpecificRevision(
      @PathVariable Long dealId, @PathVariable Integer revisionId) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.getGovernanceCommitteeByEntity(
              dealId, revisionId, true),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{companyId}/company-governance/{dealId}")
  public ResponseEntity<GovernanceViewDto> saveCompanyGovernanceWithLink(
      @PathVariable Long companyId, @PathVariable Long dealId, @RequestBody GovernanceViewDto dto) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.saveCompanyGovernanceWithLink(
              companyId, dealId, dto),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @PostMapping(value = "/{companyId}/company-governance")
  public ResponseEntity<GovernanceViewDto> saveCompanyGovernance(
      @PathVariable Long companyId, @RequestBody GovernanceViewDto dto) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.saveCompanyGovernance(companyId, dto),
          HttpStatus.CREATED);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @GetMapping(value = "/inv-portal/{dealId}")
  public ResponseEntity<GovernanceViewDto> getPortalCompanyGovernanceCommittees(
      @PathVariable Long dealId) {
    try {
      return new ResponseEntity<>(
          companyGovernanceAndCommitteeService.getGovernanceCommitteeByEntity(dealId, 0, true),
          HttpStatus.OK);
    } catch (DealNotFoundException | CompanyNotFoundException ex) {
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
  }

  @DeleteMapping(value = "/{committeeId}")
  public void deleteCommitteeMembership(@PathVariable Long committeeId) {
    companyGovernanceAndCommitteeService.deleteCommitteMembership(committeeId);
  }
}
