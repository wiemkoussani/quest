package com.africinvest.erp.controller.followUp;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.service.FollowUp.IFollowUpService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/follow-up")
public class FollowUpController {


  private final IFollowUpService followUpService;

  @PostMapping
  public ResponseEntity<FollowUpDto> saveFollowUp(
      @RequestBody FollowUpDto followUpDto) {
    return new ResponseEntity<>(followUpService.saveFollowUp(followUpDto),
        HttpStatus.CREATED);
  }

  @GetMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<FollowUpDto>> getInstrumentsPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "activityId", required = false) Long activityId,
      @RequestParam(name = "relatedToId", required = false) Long relatedToId) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(followUpService.getFollowUpPage(relatedToId, activityId, specificationConfig, pageRequest), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{followUpId}")
  public ResponseEntity<Void> deleteFollowUp(@PathVariable Long followUpId) {
    followUpService.deleteFollowUp(followUpId);
    return new ResponseEntity<>(HttpStatus.OK);
  }


}
