package com.africinvest.erp.controller.crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingActivityFilterDto;
import com.africinvest.erp.service.Crm.IActivityFundRaisingService;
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
@RequestMapping("/erp/activities/fund-raising")
public class ActivityFundRaisingController {

  private final IActivityFundRaisingService activityFundRaisingService;


  @GetMapping(value = "/{fundId}")
  public ResponseEntity<ResultListWrapper<ActivityFundRaisingDto>> getFundRaisingActivityByFund(
      @PathVariable Long fundId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        activityFundRaisingService.getFundRaisingActivityByFund(page, itemPerPage, fundId), HttpStatus.OK);
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ActivityFundRaisingDto>> getFundRaisingActivitiesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody FundRaisingActivityFilterDto filter) {

    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        activityFundRaisingService.getFundRaisingActivitiesPage(filter, pageRequest, specificationConfig),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<ActivityFundRaisingDto>> getFilteredFundRaisingActivities(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody FundRaisingActivityFilterDto filter) {
    return new ResponseEntity<>(
        activityFundRaisingService.getFilteredFundRaisingActivity(filter, page, itemsPerPage), HttpStatus.OK);
  }
}
