package com.africinvest.erp.controller.committee;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.committee.CommitteeFollowUpDto;
import com.africinvest.erp.dto.committee.FollowUpFilter;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.committee.ICommitteeFollowUpService;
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

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees/followups")
public class CommitteeFollowUpController {

  private final ICommitteeFollowUpService committeeFollowUpService;


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CommitteeFollowUpDto>> getFollowUpsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FollowUpFilter filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        committeeFollowUpService.getFollowUpsPageFromSpecification(filter, pageRequest,
            specificationConfig, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<CommitteeFollowUpDto>> getFollowUpsPageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "revisionId", required = false, defaultValue = "") Integer revisionId,

      @RequestBody FollowUpFilter filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        committeeFollowUpService.getFollowUpsPageFromSpecification(filter, pageRequest,
            specificationConfig, revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{committeeId}")
  public ResponseEntity<Void> saveCommitteeFollowUp(@PathVariable Long committeeId,
      @RequestBody CommitteeFollowUpDto followUpDto) {
    committeeFollowUpService.saveCommitteeFollowUp(committeeId, followUpDto);
    return new ResponseEntity<>(HttpStatus.CREATED);
  }

  @GetMapping(value = "/{committeeId}")
  public ResponseEntity<ResultListWrapper<CommitteeFollowUpDto>> getCommitteeFollowUps(
      @PathVariable Long committeeId) {
    return new ResponseEntity<>(
        committeeFollowUpService.getCommitteeFollowUps(committeeId, null), HttpStatus.OK);
  }

  @GetMapping(value = "/{committeeId}/revision/{revisionId}")
  public ResponseEntity<ResultListWrapper<CommitteeFollowUpDto>> getCommitteeFollowUpsAtSpecificRevision(
      @PathVariable Long committeeId, @PathVariable Integer revisionId) {
    return new ResponseEntity<>(
        committeeFollowUpService.getCommitteeFollowUps(committeeId, revisionId), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{followUpId}")
  public ResponseEntity<Void> deleteCommitteeFollowUp(@PathVariable Long followUpId) {
    committeeFollowUpService.deleteFollowUp(followUpId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/deal/{dealId}")
  public ResponseEntity<ResultListWrapper<CommitteeFollowUpDto>> getCommitteeFollowUpsByDealId(
      @PathVariable Long dealId) {
    return new ResponseEntity<>(
        committeeFollowUpService.getCommitteeFollowUpByDealId(dealId), HttpStatus.OK);
  }

  @GetMapping(value = "/fund/{fundId}")
  public ResponseEntity<ResultListWrapper<CommitteeFollowUpDto>> getCommitteeFollowUpsByfundId(
      @PathVariable Long fundId) {
    return new ResponseEntity<>(
        committeeFollowUpService.getCommitteeFollowUpByFundId(fundId), HttpStatus.OK);
  }

  @GetMapping(value = "/company/{companyId}")
  public ResponseEntity<ResultListWrapper<CommitteeFollowUpDto>> getCommitteeFollowUpsByCompanyId(
      @PathVariable Long companyId) {
    return new ResponseEntity<>(
        committeeFollowUpService.getCommitteeFollowUpByCompanyId(companyId), HttpStatus.OK);
  }

  @PostMapping(value = "/alert/{followUpId}")
  public ResponseEntity<Void> sendOwnerAlert(@PathVariable Long followUpId) {
    committeeFollowUpService.sendAlertToOwner(followUpId);
    return new ResponseEntity<>(HttpStatus.OK);
  }

}
