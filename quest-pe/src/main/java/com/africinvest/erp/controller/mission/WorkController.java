package com.africinvest.erp.controller.mission;

import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.mission.WorkDto;
import com.africinvest.erp.service.Mission.IWorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/works")
public class WorkController {

  private final IWorkService workService;

  @PostMapping(value = "/{id}")
  public ResponseEntity<WorkDto> postWork(@PathVariable Long id, @RequestBody WorkDto work) {

    return new ResponseEntity<>(workService.saveWork(id, work),
        HttpStatus.CREATED);

  }

  @GetMapping(value = "/{id}")
  public ResponseEntity<List<EventCalendarDto>> getWorkEventsByMissionId(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate, @PathVariable Long id) {
    return new ResponseEntity<>(
        workService.getWorkEventsBetweenDatesByMission(new Date(Long.valueOf(startDate)),
            new Date(Long.valueOf(endDate)), id), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/{id}")
  public ResponseEntity<List<WorkDto>> getWorksByMissionId(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate, @PathVariable Long id) {
    return new ResponseEntity<>(
        workService.getWorksBetweenDatesByMission(new Date(Long.valueOf(startDate)),
            new Date(Long.valueOf(endDate)), id), HttpStatus.OK);
  }

  @DeleteMapping(value = "/{id}")
  public void deleteWork(@PathVariable Long id) {
    workService.deleteWork(id);
  }

}
