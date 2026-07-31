package com.africinvest.erp.controller.parameters;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.service.Parameter.IMissionParameterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/parameters")
public class MissionParameterController {

  private final IMissionParameterService missionParameterService;

  @GetMapping(value = "/missions/transport-reservation-types")
  public ResponseEntity<List<ParameterDto>> getTransportReservationTypes() {
    return new ResponseEntity<>(
        missionParameterService.getTransportReservationTypes(), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/other-reservation-types")
  public ResponseEntity<List<ParameterDto>> getOtherReservationTypes() {
    return new ResponseEntity<>(
        missionParameterService.getOtherReservationTypes(), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/time-preferences")
  public ResponseEntity<List<ParameterDto>> getTimePreference() {
    return new ResponseEntity<>(
        missionParameterService.getTimePreference(), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/class-preferences")
  public ResponseEntity<List<ParameterDto>> getClassPreference() {
    return new ResponseEntity<>(
        missionParameterService.getClassPreference(), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/budget-categories")
  public ResponseEntity<List<ParameterDto>> getBudgetCategories() {
    return new ResponseEntity<>(
        missionParameterService.getBudgetCategories(), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/payment-methods")
  public ResponseEntity<List<ParameterDto>> getPaymentMethods() {
    return new ResponseEntity<>(
        missionParameterService.getPaymentMethods(), HttpStatus.OK);
  }

  @GetMapping(value = "/missions/reservation-status")
  public ResponseEntity<List<ParameterDto>> getReservationStatusList() {
    return new ResponseEntity<>(
        missionParameterService.getReservationStatusList(), HttpStatus.OK);
  }
}
