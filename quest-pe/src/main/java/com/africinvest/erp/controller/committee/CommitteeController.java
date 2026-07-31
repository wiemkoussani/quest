package com.africinvest.erp.controller.committee;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.committee.CommitteeFilterDto;
import com.africinvest.erp.dto.committee.CommitteeMeetingDto;
import com.africinvest.erp.dto.committee.CommitteeMeetingGridDto;
import com.africinvest.erp.dto.committee.CommitteeSummaryDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import lombok.RequiredArgsConstructor;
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

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees")
public class CommitteeController {

  private final ICommitteeMeetingService committeeMeetingService;


  @PostMapping()
  public ResponseEntity<CommitteeMeetingDto> saveCommittee(@RequestBody CommitteeMeetingDto committeeMeetingDto) {
    CommitteeMeetingDto savedCommitteeMeetingDto = committeeMeetingService.saveCommitteeMeeting(committeeMeetingDto);
    return new ResponseEntity<>(savedCommitteeMeetingDto, HttpStatus.CREATED);
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<CommitteeMeetingDto>> getAllCommittees(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        committeeMeetingService.getAllCommittees(page, itemPerPage), HttpStatus.OK);
  }


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CommitteeMeetingGridDto>> getCommitteesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "date") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "ruleId", required = false, defaultValue = "") Long ruleId,
      @RequestParam(name = "applyAccessRights", required = false, defaultValue = "true") boolean applyAccessRights,
      @RequestBody CommitteeFilterDto filter) throws NoSuchFieldException {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        committeeMeetingService.getCommitteePage(filter, pageRequest,
            specificationConfig, ruleId, applyAccessRights),
        HttpStatus.OK);
  }


  @GetMapping(value = "{companyId}")
  public ResponseEntity<ResultListWrapper<CommitteeMeetingDto>> getAllCommitteesByDeal(
      @PathVariable Long companyId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        committeeMeetingService.getAllCommitteesByCompany(companyId, null, page, itemPerPage),
        HttpStatus.OK);
  }

  @GetMapping(value = "/{companyId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<CommitteeMeetingDto>> getAllCommitteesByDealAtSpecificRevision(
      @PathVariable Long companyId,
      @PathVariable Integer revisionId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        committeeMeetingService.getAllCommitteesByCompany(companyId, revisionId, page, itemPerPage),
        HttpStatus.OK);
  }


  @GetMapping(value = "/summary/{id}")
  public ResponseEntity<CommitteeSummaryDto> getCommitteeSummary(@PathVariable Long id) {
    return new ResponseEntity<>(
        committeeMeetingService.getCommitteeSummaryById(id),
        HttpStatus.OK);
  }
    @GetMapping(value = "/deal/{fundId}/{companyId}")
    public ResponseEntity<List<CommitteeMeetingGridDto>> getCommitteesByDealId(@PathVariable Long fundId,@PathVariable Long companyId)
    {
        return new ResponseEntity<>(
                committeeMeetingService.getCommitteesByDealId(fundId,companyId),
                HttpStatus.OK);
    }


  @DeleteMapping(value = "/{committeeId}")
  public void deleteCommittee(@PathVariable Long committeeId) {
    committeeMeetingService.deleteCommittee(committeeId);
  }


  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<CommitteeMeetingDto>> getFilteredInvestors(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody CommitteeFilterDto filter) {
    return new ResponseEntity<>(
        committeeMeetingService.getFilteredCommittees(filter, page, itemsPerPage), HttpStatus.OK);
  }


}
