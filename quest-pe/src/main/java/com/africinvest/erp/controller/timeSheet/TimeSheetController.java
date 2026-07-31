package com.africinvest.erp.controller.timeSheet;

import com.africinvest.erp.dto.parameter.WorkCategoryDto;
import com.africinvest.erp.dto.timesheet.AnnualTimeSheetDto;
import com.africinvest.erp.dto.timesheet.DailyTimeSheetDto;
import com.africinvest.erp.dto.timesheet.MonthlyTimeSheetDto;
import com.africinvest.erp.service.timeSheet.ITimeSheetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/erp/timesheet")
public class TimeSheetController {

  private final ITimeSheetService timeSheetService;

  @GetMapping(value = "/categories")
  ResponseEntity<List<WorkCategoryDto>> getWorkCategories() {
    return new ResponseEntity<>(timeSheetService.getWorkCategories(), HttpStatus.OK);
  }

  @GetMapping(value = "/daily")
  ResponseEntity<List<DailyTimeSheetDto>> getDailyTimeSheetList(
      @RequestParam(name = "month") String month,
      @RequestParam(name = "year") int year,
      @RequestParam(name = "collaborator_id") Long collaborator_id) {
    return new ResponseEntity<>(
        timeSheetService.getDailyTimeSheetList(month, year, collaborator_id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/daily/export")
  ResponseEntity<List<DailyTimeSheetDto>> getDailyTimeSheetToExport(
      @RequestParam(name = "startDate") java.sql.Date startDate,
      @RequestParam(name = "endDate") java.sql.Date endDate,
      @RequestParam(name = "collaborator_id") Long collaborator_id) {

    return new ResponseEntity<>(
        timeSheetService.getDailyTimeSheetToExport(startDate, endDate, collaborator_id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/monthly")
  ResponseEntity<List<MonthlyTimeSheetDto>> getMonthlyTimeSheetList(
      @RequestParam(name = "month") String month,
      @RequestParam(name = "year") int year,
      @RequestParam(name = "collaborator_id") Long collaborator_id) {
    return new ResponseEntity<>(timeSheetService.getMonthlyTimeSheet(month, year, collaborator_id),
        HttpStatus.OK);
  }

  @GetMapping(value = "/annual")
  ResponseEntity<List<AnnualTimeSheetDto>> getAnnualTimeSheetList(
      @RequestParam(name = "year") int year,
      @RequestParam(name = "collaborator_id") Long collaborator_id) {
    return new ResponseEntity<>(timeSheetService.getAnnualTimeSheet(year, collaborator_id),
        HttpStatus.OK);
  }

  @PostMapping(value = "/daily")
  ResponseEntity<List<DailyTimeSheetDto>> saveDailyTimeSheetList(
      @RequestBody() List<DailyTimeSheetDto> dailyTimeSheetDtoList) {
    return new ResponseEntity<>(timeSheetService.saveDailyTimeSheetList(dailyTimeSheetDtoList),
        HttpStatus.OK);
  }

  @PostMapping(value = "/monthly")
  ResponseEntity<MonthlyTimeSheetDto> saveMonthlyTimeSheet(
      @RequestBody() MonthlyTimeSheetDto monthlyTimeSheetDto) {
    return new ResponseEntity<>(timeSheetService.saveMonthlyTimeSheet(monthlyTimeSheetDto),
        HttpStatus.OK);
  }

  @PostMapping(value = "/annual")
  ResponseEntity<AnnualTimeSheetDto> saveAnnualTimeSheet(
      @RequestBody() AnnualTimeSheetDto annualTimeSheetDto) {
    return new ResponseEntity<>(timeSheetService.saveAnnualTimeSheet(annualTimeSheetDto),
        HttpStatus.OK);
  }
}
