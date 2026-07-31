package com.africinvest.erp.controller.committee;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.committee.CommitteeTopicDto;
import com.africinvest.erp.dto.committee.CommitteeTopicFilterDto;
import com.africinvest.erp.dto.committee.CommitteeTopicGridDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.service.committee.ICommitteeTopicService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/committees/topics")
public class CommitteeTopicController {

  private final ICommitteeTopicService committeeTopicService;

  @GetMapping(value = "/type/{typeId}")
  public ResponseEntity<ResultListWrapper<CommitteeTopicGridDto>> getAllCommitteesTopic(
      @PathVariable Long typeId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        committeeTopicService.getAllCommitteesTopicGrid(page, itemPerPage, typeId),
        HttpStatus.OK);
  }


  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<CommitteeTopicGridDto>> getCommitteesTopicGridPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "date") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody CommitteeTopicFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        committeeTopicService.getCommitteesTopicGridPage(filter, pageRequest,
            specificationConfig),
        HttpStatus.OK);
  }

  @PostMapping(value = "/{committeeId}")
  public ResponseEntity<List<CommitteeTopicDto>> saveCommitteeTopic(
      @PathVariable Long committeeId,
      @RequestBody CommitteeTopicDto committeeTopicDto) {
    return new ResponseEntity<>(
        committeeTopicService.saveCommitteeTopic(committeeTopicDto, committeeId),
        HttpStatus.OK);
  }


  @GetMapping()
  public ResponseEntity<List<CommitteeTopicDto>> getAllTopics() {
    return new ResponseEntity<>(committeeTopicService.getAllTopics(), HttpStatus.OK);
  }

  @GetMapping(value = "/{committeeId}")
  public ResponseEntity<List<CommitteeTopicDto>> getTopicsByCommittee(
      @PathVariable Long committeeId) {
    return new ResponseEntity<>(committeeTopicService.getTopicsByCommitteeId(committeeId),
        HttpStatus.OK);
  }


  @GetMapping(value = "/{committeeId}/{dealId}")
  public ResponseEntity<Boolean> checkCommitteeTopicDealExistence(@PathVariable Long committeeId,
      @PathVariable Long dealId) {
    return new ResponseEntity<>(
        committeeTopicService.checkCommitteeTopicDealExistence(committeeId, dealId),
        HttpStatus.OK);
  }
}
