package com.africinvest.erp.controller.timeSheet;

import com.africinvest.erp.dto.timesheet.ActivityMonthlyBreakDown;
import com.africinvest.erp.dto.timesheet.TimeSheetReportingFilter;
import com.africinvest.erp.service.timeSheet.ITimeSheetMonthlyBreakDownReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/timesheet-reporting/monthly-breakdown")
public class TimeSheetMonthlyBreakDownReportingController {

  private final ITimeSheetMonthlyBreakDownReportingService timeSheetMonthlyBreakDownReportingService;


  @PostMapping(value = "/activities")
  ResponseEntity<List<ActivityMonthlyBreakDown>> getTotalActivityMonthlyBreakDown(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetMonthlyBreakDownReportingService.getTotalActivityMonthlyBreakDown(filter),
        HttpStatus.OK);
  }


  @PostMapping(value = "/other-activity")
  ResponseEntity<List<ActivityMonthlyBreakDown>> getOtherActivityMonthlyBreakDown(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetMonthlyBreakDownReportingService.getOtherActivitiesMonthlyBreakDown(filter),
        HttpStatus.OK);
  }

  @PostMapping(value = "/ongoing")
  ResponseEntity<List<ActivityMonthlyBreakDown>> getOngoingMonthlyBreakDown(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetMonthlyBreakDownReportingService.getOngoingOpportunityMonthlyBreakDown(filter),
        HttpStatus.OK);
  }

  @PostMapping(value = "/activities/{categoryId}")
  ResponseEntity<List<ActivityMonthlyBreakDown>> getActivitiesMonthlyBreakDown(
      @RequestBody TimeSheetReportingFilter filter,
      @RequestParam(name = "categoryId") Long categoryId) {
    return new ResponseEntity<>(
        timeSheetMonthlyBreakDownReportingService.getActivitiesMonthlyBreakDownByCategory(filter, categoryId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/existing-portfolio")
  ResponseEntity<List<ActivityMonthlyBreakDown>> getExistingPortfolioMonthlyBreakDown(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetMonthlyBreakDownReportingService.getExistingPortfolioMonthlyBreakDown(filter),
        HttpStatus.OK);
  }
}
