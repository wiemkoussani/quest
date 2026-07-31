package com.africinvest.erp.controller.mission;

import com.africinvest.erp.dto.mission.MissionAdvanceDto;
import com.africinvest.erp.service.Mission.IMissionAdvanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/mission-advances")
public class MissionAdvanceController {

  private final IMissionAdvanceService missionAdvanceService;


  @PostMapping(value = "/{id:^[0-9]*$}/{send}")
  public ResponseEntity<MissionAdvanceDto> saveMissionAdvance(
      @RequestBody MissionAdvanceDto missionAdvance, @PathVariable Long id,
      @PathVariable boolean send) {
    ResponseEntity<MissionAdvanceDto> missionAdvanceDto = null;
    if (id != null) {
      missionAdvanceDto = new ResponseEntity<>(
          missionAdvanceService.saveMissionAdvance(missionAdvance, id, send), HttpStatus.CREATED);
    }
    return missionAdvanceDto;
  }


  @DeleteMapping(value = "/{id}")
  public void deleteMissionAdvance(@PathVariable Long id) {
    missionAdvanceService.deleteMissionAdvance(id);
  }

  @GetMapping(value = "/{id}")
  public ResponseEntity<List<MissionAdvanceDto>> getMissionAdvancesByMissionId(
      @PathVariable Long id) {
    return new ResponseEntity<>(missionAdvanceService.getMissionAdvancesByMissionId(id),
        HttpStatus.OK);
  }


  @PostMapping(value = "/response/{approve}")
  public ResponseEntity<List<MissionAdvanceDto>> approveOrRejectAdvance(
      @PathVariable boolean approve, @RequestBody List<Long> ids) {
    return new ResponseEntity<>(missionAdvanceService.approveOrRejectAdvances(ids, approve),
        HttpStatus.OK);
  }

  @PostMapping()
  public void deleteAdvances(@RequestBody List<Long> ids) {
    missionAdvanceService.deleteAdvances(ids);
  }

}

