package com.africinvest.erp.controller.mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.OtherReservationDto;
import com.africinvest.erp.dto.mission.OtherReservationFilterDto;
import com.africinvest.erp.service.Mission.IOtherReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/erp/mission-other-reservation-requests")
@RequiredArgsConstructor
public class MissionOtherReservationsRequestController {

  private final IOtherReservationService otherReservationService;

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<OtherReservationDto>> getOtherReservationPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody OtherReservationFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        otherReservationService.getOtherReservationPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<List<OtherReservationDto>> findOtherReservations(
      @PathVariable Long id) {
    return new ResponseEntity<>(otherReservationService.getOtherReservations(id), HttpStatus.OK);

  }


  @DeleteMapping("/{id}")
  public void deleteOtherReservation(@PathVariable("id") Long id) {
    otherReservationService.deleteOtherReservation(id);
  }


  @PostMapping("/{missionRequestId}")
  public ResponseEntity<Void> saveOtherReservation(
      @RequestBody OtherReservationDto otherReservationsDto, @PathVariable Long missionRequestId) {
    try {
      otherReservationService.saveOtherReservation(otherReservationsDto, missionRequestId);
      return new ResponseEntity<>(HttpStatus.OK);
    } catch (Exception e) {
      return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    }
  }
}
