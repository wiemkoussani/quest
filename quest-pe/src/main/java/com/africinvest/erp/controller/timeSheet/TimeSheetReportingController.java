package com.africinvest.erp.controller.timeSheet;

import com.africinvest.erp.dto.commons.PieChartData;
import com.africinvest.erp.dto.timesheet.TimeSheetFilterParams;
import com.africinvest.erp.dto.timesheet.TimeSheetReportingFilter;
import com.africinvest.erp.service.timeSheet.ITimeSheetReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/timesheet-reporting")
public class TimeSheetReportingController {

  private final ITimeSheetReportingService timeSheetReportingService;


  @PostMapping(value = "/activities/positions")
  ResponseEntity<List<PieChartData>> getTotalActivityByPosition(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetReportingService.getTotalActivityByPosition(filter), HttpStatus.OK);
  }

  @PostMapping(value = "/activities/positions/{categoryId}")
  ResponseEntity<List<PieChartData>> getActivityByPosition(
      @RequestBody TimeSheetReportingFilter filter,
      @RequestParam(name = "categoryId") Long categoryId) {
    return new ResponseEntity<>(timeSheetReportingService.getActivitiesByPosition(filter, categoryId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/other-activities/positions")
  ResponseEntity<List<PieChartData>> getOtherActivitiesByPosition(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetReportingService.getOtherActivitiesByPosition(filter),
        HttpStatus.OK);
  }

  @PostMapping(value = "/existing-portfolio/positions")
  ResponseEntity<List<PieChartData>> existingPortfolioByPosition(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetReportingService.getExistingPortfolioByPosition(filter),
        HttpStatus.OK);
  }

  @PostMapping(value = "/ongoing/positions")
  ResponseEntity<List<PieChartData>> ongoingByPosition(
      @RequestBody TimeSheetReportingFilter filter) {
    return new ResponseEntity<>(timeSheetReportingService.getOngoingByPosition(filter), HttpStatus.OK);
  }

  @GetMapping(value = "/parameters")
  ResponseEntity<TimeSheetFilterParams> getParameters() {
    return new ResponseEntity<>(timeSheetReportingService.getParams(), HttpStatus.OK);
  }

}
