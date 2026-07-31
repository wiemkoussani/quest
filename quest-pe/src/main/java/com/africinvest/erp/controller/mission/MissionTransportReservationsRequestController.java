package com.africinvest.erp.controller.mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.MissionRequestDto;
import com.africinvest.erp.dto.mission.TransportReservationDto;
import com.africinvest.erp.dto.mission.TransportReservationFilterDto;
import com.africinvest.erp.service.Mission.ITransportReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/erp/mission-transport-reservation-requests")
@RequiredArgsConstructor
public class MissionTransportReservationsRequestController {

  private final ITransportReservationService transportReservationService;

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<TransportReservationDto>> getTransportReservationPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody TransportReservationFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        transportReservationService.getTransportReservationPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @PostMapping(value = "/missions")
  public ResponseEntity<List<TransportReservationDto>> findTransportReservations(
      @RequestBody MissionRequestDto missionRequest) {
    return new ResponseEntity<>(
        transportReservationService.getTransportReservations(missionRequest), HttpStatus.OK);
  }

  @DeleteMapping("/{id}")
  public void deleteTransportReservation(@PathVariable("id") Long id) {
    transportReservationService.deleteTransportReservation(id);
  }

  @PostMapping("/{missionRequestId}")
  public ResponseEntity<Void> saveTransportReservation(
      @RequestBody TransportReservationDto transportReservationsDto, @PathVariable Long missionRequestId) {
    try {
      transportReservationService.saveTransportReservation(transportReservationsDto, missionRequestId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (Exception e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }

}
