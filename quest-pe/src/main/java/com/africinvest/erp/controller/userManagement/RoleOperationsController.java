package com.africinvest.erp.controller.userManagement;

import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.userManagement.MetricOperationDto;
import com.africinvest.erp.dto.userManagement.OperationDto;
import com.africinvest.erp.service.UserManagement.IMetricOperationsService;
import com.africinvest.erp.service.UserManagement.IOperationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/roles/operations")
public class RoleOperationsController {

  private final IOperationsService operationsService;

  private final IMetricOperationsService metricOperationsService;


  @GetMapping()
  public ResponseEntity<Map<String, OperationDto>> getOperations() {
    ResponseEntity<Map<String, OperationDto>> responseEntity;
    Map<String, OperationDto> operationsMap = operationsService.getOperations();
    responseEntity = new ResponseEntity<>(operationsMap, HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/committees/map")
  public ResponseEntity<Map<String, CommitteeOperationDto>> getCommitteeOperationsMap() {
    ResponseEntity<Map<String, CommitteeOperationDto>> responseEntity;
    Map<String, CommitteeOperationDto> operationsMap = operationsService.getCommitteeOperationsMap();
    responseEntity = new ResponseEntity<>(operationsMap,
        HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/metrics/map")
  public ResponseEntity<Map<String, MetricOperationDto>> getMetricOperationsMap() {
    ResponseEntity<Map<String, MetricOperationDto>> responseEntity;
    Map<String, MetricOperationDto> operationsMap = metricOperationsService.getMetricOperationsMap();
    responseEntity = new ResponseEntity<>(operationsMap,
        HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/committees")
  public ResponseEntity<List<CommitteeOperationDto>> getCommitteeOperations() {
    ResponseEntity<List<CommitteeOperationDto>> responseEntity;
    List<CommitteeOperationDto> operationsMap = operationsService.getCommitteeOperations();
    responseEntity = new ResponseEntity<>(operationsMap, HttpStatus.OK);
    return responseEntity;
  }

  @GetMapping(value = "/committees/current")
  public ResponseEntity<List<CommitteeOperationDto>> getCurrentCommitteeOperations() {
    ResponseEntity<List<CommitteeOperationDto>> responseEntity;
    List<CommitteeOperationDto> rolesList = operationsService.getCurrentCommitteeOperations();
    responseEntity = new ResponseEntity<>(rolesList, HttpStatus.OK);
    return responseEntity;
  }
}
