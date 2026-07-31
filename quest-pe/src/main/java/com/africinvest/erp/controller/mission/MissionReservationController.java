package com.africinvest.erp.controller.mission;

import com.africinvest.erp.dto.mission.MissionDto;
import com.africinvest.erp.dto.mission.RealOtherReservationDto;
import com.africinvest.erp.dto.mission.RealTransportReservationDto;
import com.africinvest.erp.service.Mission.IRealReservationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/reservations")
public class MissionReservationController {

  private final IRealReservationService realReservationService;

  @PostMapping(value = "/transports/{id:^[0-9]*$}")
  public ResponseEntity<MissionDto> postTransportReservation(
      @RequestBody List<RealTransportReservationDto> reservations, @PathVariable Long id) {
    ResponseEntity<MissionDto> missionDto = null;
    if (id != null) {
      missionDto = new ResponseEntity<>(
          realReservationService.saveTransportReservation(reservations, id), HttpStatus.CREATED);
    }
    return missionDto;
  }

  @DeleteMapping(value = "/transports")
  public void deleteTransportReservation(@RequestParam("ids") List<Long> ids) {
    realReservationService.deleteTransportReservation(ids);
  }

  @PostMapping(value = "/others/{id:^[0-9]*$}")
  public ResponseEntity<MissionDto> postOtherReservation(
      @RequestBody List<RealOtherReservationDto> reservations, @PathVariable Long id) {
    ResponseEntity<MissionDto> missionDto = null;
    if (id != null) {
      missionDto = new ResponseEntity<>(
          realReservationService.saveOtherReservation(reservations, id), HttpStatus.CREATED);
    }
    return missionDto;
  }


  @DeleteMapping(value = "/others")
  public void deleteOtherReservation(@RequestParam("ids") List<Long> ids) {
    realReservationService.deleteOtherReservation(ids);
  }
}
