package com.africinvest.erp.controller.investor;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.fundRaising.ActivityFundRaisingDto;
import com.africinvest.erp.service.Crm.IActivityFundRaisingService;
import com.africinvest.erp.service.Crm.IActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/investors/activities")
public class InvestorActivityController {

  private final IActivityService activityService;
  private final IActivityFundRaisingService activityFundRaisingService;


  @GetMapping(value = "/{investorId}")
  public ResponseEntity<ResultListWrapper<ActivityDto>> getInvestorActivities(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        activityService.getInvestorActivities(investorId, page, itemPerPage), HttpStatus.OK);
  }

  @PostMapping()
  public ResponseEntity<ActivityDto> postActivity(@RequestBody ActivityDto activityDto) {
    ResponseEntity<ActivityDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    if (activityDto != null) {
      responseEntity = new ResponseEntity<>(activityService.saveActivity(activityDto),
          HttpStatus.CREATED);
    }
    return responseEntity;
  }

  @GetMapping(value = "/fund-raising/{investorId}")
  public ResponseEntity<ResultListWrapper<ActivityFundRaisingDto>> getInvestorFundRaisingActivities(
      @PathVariable Long investorId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int pageNumber,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage) {
    return new ResponseEntity<>(
        activityFundRaisingService.getFundRaisingActivityByInvestor(investorId, pageNumber, itemPerPage),
        HttpStatus.OK);

  }
}
