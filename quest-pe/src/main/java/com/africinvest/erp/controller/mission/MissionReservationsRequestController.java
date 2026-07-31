package com.africinvest.erp.controller.mission;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.mission.MissionRequestDto;
import com.africinvest.erp.service.Mission.IMissionRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/mission-requests")
@RequiredArgsConstructor
public class MissionReservationsRequestController {

  private final IMissionRequestService missionRequestService;


  @PostMapping()
  public ResponseEntity<MissionRequestDto> postRequest(@RequestBody MissionRequestDto request) {

    ResponseEntity<MissionRequestDto> requestDto = null;
    if (request != null) {
      requestDto = new ResponseEntity<>(
          missionRequestService.saveMissionRequest(request), HttpStatus.CREATED);
    }
    return requestDto;
  }


  @DeleteMapping(value = "/{requestId}")
  public void deleteMissionRequest(@PathVariable Long requestId) {
    missionRequestService.deleteMissionRequest(requestId);
  }

  @GetMapping()
  public ResponseEntity<ResultListWrapper<MissionRequestDto>> getAllMissionRequests(
      @RequestParam(name = "page", defaultValue = "0") int page,
      @RequestParam(name = "itemPerPage", defaultValue = "15") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {

    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    ResultListWrapper<MissionRequestDto> requests = missionRequestService.getAllMissionRequests(
        page, itemPerPage, specificationConfig);

    return new ResponseEntity<>(requests, HttpStatus.OK);
  }

  @GetMapping(value = "/{id:^[0-9]*$}")
  public ResponseEntity<MissionRequestDto> getRequest(@PathVariable Long id) {
    ResponseEntity<MissionRequestDto> response = new ResponseEntity<>(
        HttpStatus.NOT_FOUND);
    if (id != null) {

      MissionRequestDto missionRequestDto = missionRequestService.getRequest(id);
      return new ResponseEntity<>(missionRequestDto, HttpStatus.OK);

    }
    return response;
  }


}

